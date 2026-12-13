(function () {
    const ROUTE_URL = 'https://data.geopf.fr/navigation/itineraire';

    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-readonly-route-map]').forEach(initReadonlyMap);
    });

    function initReadonlyMap(mapElement) {
        const statusElement = mapElement
                .closest('.request-map-card')
                ?.querySelector('[data-readonly-route-status]');

        if (!window.L) {
            setStatus(statusElement, 'La carte est indisponible pour le moment.');
            return;
        }

        const pickup = readPoint(mapElement, 'pickup');
        const destination = readPoint(mapElement, 'destination');
        const defaultLat = parseNumber(mapElement.dataset.defaultLat) || 48.8566;
        const defaultLon = parseNumber(mapElement.dataset.defaultLon) || 2.3522;

        const map = L.map(mapElement, {
            zoomControl: true,
            scrollWheelZoom: false,
            dragging: true,
            doubleClickZoom: false,
            boxZoom: false,
            keyboard: false
        }).setView([defaultLat, defaultLon], 12);

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; OpenStreetMap contributors'
        }).addTo(map);

        window.setTimeout(() => map.invalidateSize(), 100);

        if (!pickup || !destination) {
            setStatus(statusElement, 'Coordonnées indisponibles pour cette demande.');
            return;
        }

        addMarker(map, pickup);
        addMarker(map, destination);
        setStatus(statusElement, 'Calcul du trajet...');

        fetchRoute(pickup, destination)
                .then((route) => {
                    if (route.latLngs.length > 1) {
                        drawRoute(map, route.latLngs);
                        setStatus(statusElement, route.distance
                                ? `Trajet affiché sur la carte, ≈ ${formatDistance(route.distance)} km.`
                                : 'Trajet affiché sur la carte.');
                        return;
                    }

                    drawDirectLine(map, pickup, destination);
                    setStatus(statusElement, `Itinéraire indisponible, ligne directe affichée, ≈ ${formatDistance(distanceBetween(pickup, destination))} km.`);
                })
                .catch(() => {
                    drawDirectLine(map, pickup, destination);
                    setStatus(statusElement, `Itinéraire indisponible, ligne directe affichée, ≈ ${formatDistance(distanceBetween(pickup, destination))} km.`);
                });
    }

    function readPoint(mapElement, role) {
        const latitude = parseNumber(mapElement.dataset[`${role}Lat`]);
        const longitude = parseNumber(mapElement.dataset[`${role}Lon`]);
        const label = mapElement.dataset[`${role}Label`] || '';

        if (latitude === null || longitude === null) {
            return null;
        }

        return {
            latitude,
            longitude,
            label
        };
    }

    function addMarker(map, point) {
        L.marker([point.latitude, point.longitude])
                .addTo(map)
                .bindPopup(point.label);
    }

    async function fetchRoute(start, end) {
        const url = new URL(ROUTE_URL);
        url.searchParams.set('resource', 'bdtopo-osrm');
        url.searchParams.set('start', `${start.longitude},${start.latitude}`);
        url.searchParams.set('end', `${end.longitude},${end.latitude}`);
        url.searchParams.set('profile', 'car');
        url.searchParams.set('optimization', 'fastest');
        url.searchParams.set('geometryFormat', 'geojson');
        url.searchParams.set('distanceUnit', 'kilometer');
        url.searchParams.set('timeUnit', 'minute');
        url.searchParams.set('crs', 'EPSG:4326');

        const response = await fetch(url.toString(), {
            headers: {
                Accept: 'application/json'
            }
        });

        if (!response.ok) {
            throw new Error('Route request failed');
        }

        const data = await response.json();
        return {
            latLngs: extractLatLngs(data),
            distance: extractDistance(data)
        };
    }

    function extractLatLngs(data) {
        const route = Array.isArray(data.routes) ? data.routes[0] : null;
        const feature = Array.isArray(data.features) ? data.features[0] : null;
        const candidates = [
            data.geometry && data.geometry.coordinates,
            feature && feature.geometry && feature.geometry.coordinates,
            route && route.geometry && route.geometry.coordinates,
            data.coordinates
        ];

        for (const coordinates of candidates) {
            const latLngs = coordinatesToLatLngs(coordinates);

            if (latLngs.length > 1) {
                return latLngs;
            }
        }

        return [];
    }

    function coordinatesToLatLngs(coordinates) {
        if (!Array.isArray(coordinates)) {
            return [];
        }

        if (coordinates.length >= 2 && typeof coordinates[0] === 'number' && typeof coordinates[1] === 'number') {
            return [[coordinates[1], coordinates[0]]];
        }

        return coordinates.flatMap(coordinatesToLatLngs);
    }

    function extractDistance(data) {
        const route = Array.isArray(data.routes) ? data.routes[0] : null;
        const feature = Array.isArray(data.features) ? data.features[0] : null;
        const properties = feature && feature.properties ? feature.properties : {};

        return parseNumber(
                data.distance
                ?? data.totalDistance
                ?? properties.distance
                ?? properties.totalDistance
                ?? (route && route.distance)
        );
    }

    function drawRoute(map, latLngs) {
        const routeLayer = L.polyline(latLngs, {
            color: '#155f35',
            weight: 4,
            opacity: 0.85
        }).addTo(map);

        map.fitBounds(routeLayer.getBounds(), {
            padding: [28, 28],
            maxZoom: 15
        });
    }

    function drawDirectLine(map, start, end) {
        const directLineLayer = L.polyline(
                [
                    [start.latitude, start.longitude],
                    [end.latitude, end.longitude]
                ],
                {
                    color: '#155f35',
                    weight: 3,
                    opacity: 0.75,
                    dashArray: '7 8'
                }
        ).addTo(map);

        map.fitBounds(directLineLayer.getBounds(), {
            padding: [28, 28],
            maxZoom: 15
        });
    }

    function distanceBetween(start, end) {
        const radius = 6371;
        const deltaLatitude = toRadians(end.latitude - start.latitude);
        const deltaLongitude = toRadians(end.longitude - start.longitude);
        const startLatitude = toRadians(start.latitude);
        const endLatitude = toRadians(end.latitude);
        const angle = Math.sin(deltaLatitude / 2) ** 2
                + Math.cos(startLatitude) * Math.cos(endLatitude) * Math.sin(deltaLongitude / 2) ** 2;

        return radius * 2 * Math.atan2(Math.sqrt(angle), Math.sqrt(1 - angle));
    }

    function toRadians(value) {
        return value * Math.PI / 180;
    }

    function formatDistance(distance) {
        return distance.toLocaleString('fr-FR', {
            minimumFractionDigits: distance < 10 ? 1 : 0,
            maximumFractionDigits: distance < 10 ? 1 : 0
        });
    }

    function parseNumber(value) {
        if (value === null || value === undefined || value === '') {
            return null;
        }

        const number = Number(value);
        return Number.isFinite(number) ? number : null;
    }

    function setStatus(statusElement, message) {
        if (statusElement) {
            statusElement.textContent = message;
        }
    }
})();
