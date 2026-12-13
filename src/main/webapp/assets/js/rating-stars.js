(function () {
    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-rating-stars]').forEach(initRatingStars);
    });

    function initRatingStars(root) {
        const inputs = Array.from(root.querySelectorAll('.rating-star-input'));
        const labels = inputs.map((input) => root.querySelector(`label[for="${input.id}"]`));

        inputs.forEach((input) => {
            input.addEventListener('change', () => updateStars(root, inputs, labels, Number(input.value)));

            const label = root.querySelector(`label[for="${input.id}"]`);
            if (label) {
                label.addEventListener('mouseenter', () => updateStars(root, inputs, labels, Number(input.value)));
            }
        });

        root.addEventListener('mouseleave', () => updateStars(root, inputs, labels, selectedScore(inputs)));
        updateStars(root, inputs, labels, selectedScore(inputs));
    }

    function selectedScore(inputs) {
        const selectedInput = inputs.find((input) => input.checked);
        return selectedInput ? Number(selectedInput.value) : 0;
    }

    function updateStars(root, inputs, labels, score) {
        labels.forEach((label, index) => {
            const icon = label && label.querySelector('.ph, .ph-fill');
            const active = index < score;

            if (!label || !icon) {
                return;
            }

            label.classList.toggle('is-active', active);
            icon.className = active ? 'ph-fill ph-star' : 'ph ph-star';
        });

        root.dataset.selectedScore = String(score);
    }
})();
