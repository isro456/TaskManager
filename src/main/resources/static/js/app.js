'use strict';

/* Small presentation enhancements. No backend behaviour is implemented here. */
document.addEventListener('DOMContentLoaded', () => {
    // Live character counters on create/edit forms.
    document.querySelectorAll('[data-char-counter]').forEach((counter) => {
        const fieldId = counter.dataset.charCounter;
        const field = document.getElementById(fieldId);
        if (!field) return;

        const updateCounter = () => {
            const max = field.maxLength > 0 ? field.maxLength : 0;
            counter.textContent = max ? `${field.value.length} / ${max}` : String(field.value.length);
            counter.classList.toggle('is-near-limit', max > 0 && field.value.length >= max * 0.9);
        };

        field.addEventListener('input', updateCounter);
        updateCounter();
    });

    // Present due dates in a human-friendly way and highlight overdue items.
    document.querySelectorAll('[data-deadline][data-due-date]').forEach((deadline) => {
        const rawDate = deadline.dataset.dueDate;
        const label = deadline.querySelector('.deadline-label');
        if (!rawDate || !label) return;

        const parts = rawDate.split('-').map(Number);
        if (parts.length !== 3 || parts.some(Number.isNaN)) return;

        const dueDate = new Date(parts[0], parts[1] - 1, parts[2]);
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        const daysLeft = Math.round((dueDate.getTime() - today.getTime()) / 86400000);
        const formattedDate = dueDate.toLocaleDateString('ru-RU');

        deadline.title = `Срок выполнения: ${formattedDate}`;
        if (deadline.dataset.taskDone === 'true') {
            label.textContent = formattedDate;
            deadline.classList.add('deadline-complete');
            return;
        }

        if (daysLeft < 0) {
            label.textContent = `Просрочено на ${Math.abs(daysLeft)} дн.`;
            deadline.classList.add('deadline-overdue');
        } else if (daysLeft === 0) {
            label.textContent = 'Сегодня';
            deadline.classList.add('deadline-today');
        } else if (daysLeft === 1) {
            label.textContent = 'Завтра';
            deadline.classList.add('deadline-soon');
        } else if (daysLeft <= 7) {
            label.textContent = `Через ${daysLeft} дн.`;
            deadline.classList.add('deadline-soon');
        } else {
            label.textContent = formattedDate;
        }
    });

    // Ask before destructive form submissions.
    document.querySelectorAll('form[data-confirm-submit]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            const message = form.dataset.confirmSubmit;
            if (message && !window.confirm(message)) {
                event.preventDefault();
            }
        });
    });
});
