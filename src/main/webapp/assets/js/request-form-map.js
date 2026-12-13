(function () {
    const COMPLETION_URL = 'https://data.geopf.fr/geocodage/completion/';
    const REVERSE_URL = 'https://data.geopf.fr/geocodage/reverse';
    const ROUTE_URL = 'https://data.geopf.fr/navigation/itineraire';
    const DEBOUNCE_DELAY = 300;
    const MIN_QUERY_LENGTH = 3;

    const pointConfig = {
        pickup: {
            inputId: 'pickupLocation',
            latitudeId: 'pickupLatitude',
            longitudeId: 'pickupLongitude',
            label: 'Point de départ'
        },
        destination: {
            inputId: 'destination',
            latitudeId: 'destinationLatitude',
            longitudeId: 'destinationLongitude',
            label: 'Destination'
        }
    };

    const points = {};
    const autocompleteTimers = {};
    const mapElement = document.getElementById('requestMap');
    const statusElement = document.getElementById('requestMapStatus');
    const distanceElement = document.querySelector('.request-trip-preview__distance');
    const useCurrentLocationButton = document.getElementById('useCurrentLocationButton');
    let map = null;
    let routeLayer = null;
    let directLineLayer = null;
    let routeRequestId = 0;

    document.addEventListener('DOMContentLoaded', init);

    function init() {
        initMap();
        initAddressInputs();
        initCurrentLocationButton();
        loadInitialPoints();
        updateMap();
    }

    function initMap() {
        if (!mapElement || !window.L) {
            setStatus('La carte est indisponible pour le moment.');
            return;
        }

        const defaultLat = parseNumber(mapElement.dataset.defaultLat) || 48.8566;
        const defaultLon = parseNumber(mapElement.dataset.defaultLon) || 2.3522;

        map = L.map(mapElement, {
            zoomControl: true,
            scrollWheelZoom: false
        }).setView([defaultLat, defaultLon], 12);

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; OpenStreetMap contributors'
        }).addTo(map);

        window.setTimeout(() => map.invalidateSize(), 100);
    }

    function initAddressInputs() {
        document.querySelectorAll('[data-address-input]').forEach((input) => {
            const role = input.dataset.addressRole;
            const suggestions = document.getElementById(input.getAttribute('aria-controls'));

            input.addEventListener('input', () => {
                clearCoordinates(role);
                clearPoint(role);
                scheduleAutocomplete(input, suggestions);
                updateMap();
            });

            input.addEventListener('focus', () => {
                if (input.value.trim().length >= MIN_QUERY_LENGTH) {
                    scheduleAutocomplete(input, suggestions);
                }
            });

            input.addEventListener('blur', () => {
                window.setTimeout(() => hideSuggestions(input, suggestions), 160);
            });
        });
    }

    function initCurrentLocationButton() {
        if (!useCurrentLocationButton) {
            return;
        }

        useCurrentLocationButton.addEventListener('click', () => {
            if (!navigator.geolocation) {
                setStatus('La géolocalisation n’est pas disponible sur ce navigateur.');
                return;
            }

            setPickupLoading(true);
            setStatus('Recherche de votre position...');

            navigator.geolocation.getCurrentPosition(
                    async (position) => {
                        const latitude = position.coords.latitude;
                        const longitude = position.coords.longitude;
                        const address = await reverseGeocode(latitude, longitude);
                        const label = address || 'Position actuelle';

                        setInputValue('pickup', label);
                        setCoordinates('pickup', latitude, longitude);
                        setPoint('pickup', latitude, longitude, label);
                        setPickupLoading(false);
                        setStatus(address ? 'Position actuelle renseignée.' : 'Position actuelle récupérée.');
                        updateMap();
                    },
                    () => {
                        setPickupLoading(false);
                        setStatus('Impossible de récupérer votre position.');
                    },
                    {
                        enableHighAccuracy: true,
                        timeout: 10000,
                        maximumAge: 60000
                    }
            );
        });
    }

    function loadInitialPoints() {
        Object.keys(pointConfig).forEach((role) => {
            const latitudeInput = document.getElementById(pointConfig[role].latitudeId);
            const longitudeInput = document.getElementById(pointConfig[role].longitudeId);
            const input = document.getElementById(pointConfig[role].inputId);
            const latitude = parseNumber(latitudeInput && latitudeInput.value);
            const longitude = parseNumber(longitudeInput && longitudeInput.value);

            if (latitude !== null && longitude !== null) {
                setPoint(role, latitude, longitude, input.value || pointConfig[role].label);
            }
        });
    }

    function scheduleAutocomplete(input, suggestions) {
        const role = input.dataset.addressRole;
        window.clearTimeout(autocompleteTimers[role]);

        const query = input.value.trim();
        if (query.length < MIN_QUERY_LENGTH) {
            hideSuggestions(input, suggestions);
            return;
        }

        autocompleteTimers[role] = window.setTimeout(() => {
            fetchSuggestions(query)
                    .then((items) => renderSuggestions(input, suggestions, items))
                    .catch(() => hideSuggestions(input, suggestions));
        }, DEBOUNCE_DELAY);
    }

    async function fetchSuggestions(query) {
        const url = new URL(COMPLETION_URL);
        url.searchParams.set('text', query);
        url.searchParams.set('type', 'StreetAddress,PositionOfInterest');
        url.searchParams.set('maximumResponses', '5');

        const response = await fetch(url.toString(), {
            headers: {
                Accept: 'application/json'
            }
        });

        if (!response.ok) {
            throw new Error('Autocomplete request failed');
        }

        const data = await response.json();
        return normalizeSuggestions(data);
    }

    function normalizeSuggestions(data) {
        const rawItems = Array.isArray(data.results)
                ? data.results
                : Array.isArray(data.features)
                        ? data.features
                        : [];

        return rawItems
                .map((item) => {
                    const properties = item.properties || {};
                    const coordinates = item.geometry && item.geometry.coordinates;
                    const label = item.fulltext || properties.label || properties.name || item.name || item.street;
                    const city = item.city || properties.city || properties.citycode || '';
                    const postcode = item.zipcode || properties.postcode || '';
                    const longitude = parseNumber(item.x ?? item.lon ?? item.longitude ?? (coordinates && coordinates[0]));
                    const latitude = parseNumber(item.y ?? item.lat ?? item.latitude ?? (coordinates && coordinates[1]));

                    return {
                        label,
                        meta: [postcode, city].filter(Boolean).join(' '),
                        latitude,
                        longitude
                    };
                })
                .filter((item) => item.label && item.latitude !== null && item.longitude !== null);
    }

    function renderSuggestions(input, suggestions, items) {
        if (!suggestions || items.length === 0) {
            hideSuggestions(input, suggestions);
            return;
        }

        suggestions.textContent = '';
        items.forEach((item) => {
            const button = document.createElement('button');
            const label = document.createElement('span');
            const meta = document.createElement('span');

            button.type = 'button';
            button.className = 'address-suggestion';
            label.className = 'address-suggestion__label';
            meta.className = 'address-suggestion__meta';
            label.textContent = item.label;
            meta.textContent = item.meta;

            button.append(label, meta);
            button.addEventListener('click', () => selectSuggestion(input, suggestions, item));
            suggestions.append(button);
        });

        suggestions.hidden = false;
        input.setAttribute('aria-expanded', 'true');
    }

    function selectSuggestion(input, suggestions, item) {
        const role = input.dataset.addressRole;

        input.value = item.label;
        setCoordinates(role, item.latitude, item.longitude);
        setPoint(role, item.latitude, item.longitude, item.label);
        hideSuggestions(input, suggestions);
        updateMap();
    }

    function hideSuggestions(input, suggestions) {
        if (suggestions) {
            suggestions.hidden = true;
            suggestions.textContent = '';
        }

        if (input) {
            input.setAttribute('aria-expanded', 'false');
        }
    }

    async function reverseGeocode(latitude, longitude) {
        try {
            const url = new URL(REVERSE_URL);
            url.searchParams.set('lat', latitude.toString());
            url.searchParams.set('lon', longitude.toString());
            url.searchParams.set('maximumResponses', '1');

            const response = await fetch(url.toString(), {
                headers: {
                    Accept: 'application/json'
                }
            });

            if (!response.ok) {
                return null;
            }

            const items = normalizeSuggestions(await response.json());
            return items.length > 0 ? items[0].label : null;
        } catch (error) {
            return null;
        }
    }

    function updateMap() {
        updateMarkers();
        updateRoute();
    }

    function updateMarkers() {
        if (!map) {
            return;
        }

        const bounds = [];

        Object.keys(points).forEach((role) => {
            const point = points[role];

            if (!point.marker) {
                point.marker = L.marker([point.latitude, point.longitude]).addTo(map);
            }

            point.marker.setLatLng([point.latitude, point.longitude]);
            point.marker.bindPopup(point.label);
            bounds.push([point.latitude, point.longitude]);
        });

        if (bounds.length > 1) {
            map.fitBounds(bounds, {
                padding: [28, 28],
                maxZoom: 15
            });
        } else if (bounds.length === 1) {
            map.setView(bounds[0], 14);
        }
    }

    function updateRoute() {
        routeRequestId += 1;
        removeRouteLayers();

        const start = points.pickup;
        const end = points.destination;

        if (!start || !end) {
            setDistance(null);
            if (Object.keys(points).length > 0) {
                setStatus('Sélectionnez le point de départ et la destination pour afficher le trajet.');
            }
            return;
        }

        const currentRequestId = routeRequestId;
        setStatus('Calcul du trajet...');

        fetchRoute(start, end)
                .then((route) => {
                    if (currentRequestId !== routeRequestId) {
                        return;
                    }

                    if (route.latLngs.length > 1) {
                        drawRoute(route.latLngs);
                        setDistance(route.distance || distanceBetween(start, end));
                        setStatus('Trajet affiché sur la carte.');
                        return;
                    }

                    drawDirectLine(start, end);
                    setDistance(distanceBetween(start, end));
                    setStatus('Itinéraire indisponible, ligne directe affichée.');
                })
                .catch(() => {
                    if (currentRequestId !== routeRequestId) {
                        return;
                    }

                    drawDirectLine(start, end);
                    setDistance(distanceBetween(start, end));
                    setStatus('Itinéraire indisponible, ligne directe affichée.');
                });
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

    function drawRoute(latLngs) {
        if (!map) {
            return;
        }

        routeLayer = L.polyline(latLngs, {
            color: '#155f35',
            weight: 4,
            opacity: 0.85
        }).addTo(map);

        map.fitBounds(routeLayer.getBounds(), {
            padding: [28, 28],
            maxZoom: 15
        });
    }

    function drawDirectLine(start, end) {
        if (!map) {
            return;
        }

        directLineLayer = L.polyline(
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

    function removeRouteLayers() {
        if (routeLayer && map) {
            map.removeLayer(routeLayer);
        }

        if (directLineLayer && map) {
            map.removeLayer(directLineLayer);
        }

        routeLayer = null;
        directLineLayer = null;
    }

    function setPoint(role, latitude, longitude, label) {
        clearPoint(role);
        points[role] = {
            latitude,
            longitude,
            label
        };
    }

    function clearPoint(role) {
        const point = points[role];

        if (point && point.marker && map) {
            map.removeLayer(point.marker);
        }

        delete points[role];
    }

    function setCoordinates(role, latitude, longitude) {
        const config = pointConfig[role];

        if (!config) {
            return;
        }

        document.getElementById(config.latitudeId).value = latitude.toFixed(6);
        document.getElementById(config.longitudeId).value = longitude.toFixed(6);
    }

    function clearCoordinates(role) {
        const config = pointConfig[role];

        if (!config) {
            return;
        }

        document.getElementById(config.latitudeId).value = '';
        document.getElementById(config.longitudeId).value = '';
    }

    function setInputValue(role, value) {
        const config = pointConfig[role];
        const input = config && document.getElementById(config.inputId);

        if (input) {
            input.value = value;
        }
    }

    function setStatus(message) {
        if (statusElement) {
            statusElement.textContent = message;
        }
    }

    function setDistance(distance) {
        if (!distanceElement) {
            return;
        }

        distanceElement.textContent = distance === null ? '≈ -- km' : `≈ ${formatDistance(distance)} km`;
    }

    function setPickupLoading(isLoading) {
        if (!useCurrentLocationButton) {
            return;
        }

        useCurrentLocationButton.disabled = isLoading;
        useCurrentLocationButton.querySelector('span').textContent = isLoading
                ? 'Recherche...'
                : 'Utiliser ma position';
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
})();
