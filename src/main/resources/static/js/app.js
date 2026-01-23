document.addEventListener('DOMContentLoaded', function () {
    htmx.config.defaultSwapStyle = 'innerHTML';
    htmx.config.historyCacheSize = 10;

    // CSRF token handling for HTMX requests
    document.body.addEventListener('htmx:configRequest', function (event) {
        // Try to get CSRF token from cookie
        const csrfCookie = document.cookie
            .split('; ')
            .find(row => row.startsWith('XSRF-TOKEN='));

        if (csrfCookie) {
            const csrfToken = decodeURIComponent(csrfCookie.split('=')[1]);
            event.detail.headers['X-XSRF-TOKEN'] = csrfToken;
        }

        // Also try from meta tag as fallback
        const csrfMeta = document.querySelector('meta[name="_csrf"]');
        const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
        if (csrfMeta && csrfHeaderMeta) {
            event.detail.headers[csrfHeaderMeta.content] = csrfMeta.content;
        }
    });

    document.body.addEventListener('htmx:beforeRequest', function (event) {
        const indicator = event.detail.elt.querySelector('.htmx-indicator');
        if (indicator) {
            indicator.classList.remove('hidden');
        }
    });

    document.body.addEventListener('htmx:afterRequest', function (event) {
        const indicator = event.detail.elt.querySelector('.htmx-indicator');
        if (indicator) {
            indicator.classList.add('hidden');
        }

        // Open workout modal after successful workout button requests
        const buttonId = event.detail.elt.id;
        if (buttonId === 'start-workout-button' || buttonId === 'continue-workout-button') {
            if (event.detail.successful) {
                // Short delay to ensure content is loaded
                setTimeout(function () {
                    window.dispatchEvent(new CustomEvent('open-workout-modal'));
                }, 50);
            }
        }
    });

    document.body.addEventListener('htmx:responseError', function (event) {
        showToast('Произошла ошибка. Попробуйте еще раз.', 'error');
    });
});

function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = `toast flex items-center gap-3 px-4 py-3 rounded-xl shadow-lg ${type === 'error' ? 'bg-red-500/90' :
        type === 'warning' ? 'bg-yellow-500/90' :
            'bg-[#F97316]/90'
        } text-white text-sm backdrop-blur-sm`;

    const icon = type === 'error' ?
        '<svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/></svg>' :
        '<svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/></svg>';

    toast.innerHTML = `${icon}<span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.classList.add('toast-exit');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

function workoutTimer() {
    return {
        startTime: null,
        elapsed: 0,
        timer: null,

        init() {
            const startTimeAttr = this.$el.dataset.startTime;
            if (startTimeAttr) {
                this.startTime = new Date(startTimeAttr);
                this.startTimer();
            }
        },

        startTimer() {
            this.updateElapsed();
            this.timer = setInterval(() => this.updateElapsed(), 1000);
        },

        updateElapsed() {
            if (this.startTime) {
                this.elapsed = Math.floor((Date.now() - this.startTime.getTime()) / 1000);
            }
        },

        get formattedTime() {
            const hours = Math.floor(this.elapsed / 3600);
            const minutes = Math.floor((this.elapsed % 3600) / 60);
            const seconds = this.elapsed % 60;

            if (hours > 0) {
                return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
            }
            return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
        },

        destroy() {
            if (this.timer) {
                clearInterval(this.timer);
            }
        }
    };
}

function exerciseSearch() {
    return {
        query: '',
        debounceTimer: null,

        search() {
            clearTimeout(this.debounceTimer);
            this.debounceTimer = setTimeout(() => {
                htmx.trigger(this.$refs.searchInput, 'search');
            }, 300);
        }
    };
}

function progressChart() {
    return {
        chart: null,

        init() {
            this.renderChart();
        },

        renderChart() {
            const canvas = this.$refs.chartCanvas;
            if (!canvas) return;

            const dataAttr = canvas.dataset.progress;
            if (!dataAttr) return;

            const data = JSON.parse(dataAttr);

            if (this.chart) {
                this.chart.destroy();
            }

            const ctx = canvas.getContext('2d');
            const gradient = ctx.createLinearGradient(0, 0, 0, 200);
            gradient.addColorStop(0, 'rgba(249, 115, 22, 0.3)');
            gradient.addColorStop(1, 'rgba(249, 115, 22, 0)');

            this.chart = new Chart(ctx, {
                type: 'line',
                data: {
                    labels: data.map(d => d.date),
                    datasets: [{
                        label: 'Вес (кг)',
                        data: data.map(d => d.weight),
                        borderColor: '#F97316',
                        backgroundColor: gradient,
                        fill: true,
                        tension: 0.4,
                        borderWidth: 3,
                        pointRadius: 4,
                        pointBackgroundColor: '#F97316',
                        pointBorderColor: '#0A0A0A',
                        pointBorderWidth: 2
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false },
                        tooltip: {
                            backgroundColor: '#1A1A1A',
                            titleColor: '#999',
                            bodyColor: '#F97316',
                            borderColor: '#333',
                            borderWidth: 1,
                            padding: 12,
                            displayColors: false
                        }
                    },
                    scales: {
                        x: {
                            grid: { color: '#222', drawBorder: false },
                            ticks: { color: '#666', font: { size: 10 } }
                        },
                        y: {
                            grid: { color: '#222', drawBorder: false },
                            ticks: { color: '#666', font: { size: 10 } }
                        }
                    }
                }
            });
        },

        destroy() {
            if (this.chart) {
                this.chart.destroy();
            }
        }
    };
}

function calendarComponent() {
    return {
        selectedDate: null,

        selectDate(date, hasWorkout) {
            this.selectedDate = date;
            if (hasWorkout) {
                htmx.ajax('GET', `/calendar/workout/${hasWorkout}`, {
                    target: '#workout-details',
                    swap: 'innerHTML'
                });
            }
        }
    };
}

function exerciseSelector() {
    return {
        searchQuery: '',
        selectedMuscle: '',
        selectedEquipment: '',
        showMuscleModal: false,
        showEquipmentModal: false,

        getMuscleLabel(value) {
            const labels = {
                'CHEST': 'Грудь',
                'BACK': 'Спина',
                'LEGS': 'Ноги',
                'SHOULDERS': 'Плечи',
                'ARMS': 'Руки',
                'CORE': 'Пресс',
                'CARDIO': 'Кардио'
            };
            return labels[value] || value;
        },

        getEquipmentLabel(value) {
            const labels = {
                'BARBELL': 'Штанга',
                'DUMBBELL': 'Гантели',
                'MACHINE': 'Тренажер',
                'BODYWEIGHT': 'Свой вес',
                'CABLE': 'Блок',
                'OTHER': 'Другое'
            };
            return labels[value] || value;
        },

        filterExercises() {
            const items = Array.from(document.querySelectorAll('.exercise-item'));
            let visibleCount = 0;

            items.forEach(item => {
                const name = item.dataset.name.toLowerCase();
                const muscle = item.dataset.muscle;
                const equipment = item.dataset.equipment;

                const matchesSearch = !this.searchQuery || name.includes(this.searchQuery.toLowerCase());
                const matchesMuscle = !this.selectedMuscle || muscle === this.selectedMuscle;
                const matchesEquipment = !this.selectedEquipment || equipment === this.selectedEquipment;

                if (matchesSearch && matchesMuscle && matchesEquipment) {
                    item.style.display = 'flex';
                    visibleCount++;
                } else {
                    item.style.display = 'none';
                }
            });

            const noResults = document.getElementById('no-results');
            if (noResults) {
                noResults.style.display = visibleCount === 0 ? 'flex' : 'none';
            }
        }
    };
}

document.addEventListener('alpine:init', () => {
    Alpine.data('workoutTimer', workoutTimer);
    Alpine.data('exerciseSearch', exerciseSearch);
    Alpine.data('progressChart', progressChart);
    Alpine.data('calendarComponent', calendarComponent);
    Alpine.data('exerciseSelector', exerciseSelector);
});
