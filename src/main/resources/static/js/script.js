/**
 * Online Library - Main JavaScript File
 *
 * @author Student
 * @version 1.0
 * @description Handles frontend interactions, animations, and API calls
 */

// Main application namespace
const OnlineLibrary = {
    config: {
        apiBaseUrl: '',
        debounceDelay: 300,
        animationDuration: 300
    },

    // Initialize all functionality
    init: function() {
        this.initializeComponents();
        this.bindEvents();
        this.setupInterceptors();
        console.log('Online Library initialized');
    },

    // Initialize all components
    initializeComponents: function() {
        this.autoDismissAlerts();
        this.initTooltips();
        this.initBookCards();
        this.initSearch();
        this.initForms();
        this.initMobileMenu();
        this.initImageLoading();
        this.initPagination();
        this.initFilters();
    },

    // Bind event listeners
    bindEvents: function() {
        this.bindSearchEvents();
        this.bindFormEvents();
        this.bindBookEvents();
        this.bindUIEvents();
    }
};

// Alert and Notification System
OnlineLibrary.Alerts = {
    // Auto-dismiss alerts after 5 seconds
    autoDismissAlerts: function() {
        const alerts = document.querySelectorAll('.alert');
        alerts.forEach(function(alert) {
            setTimeout(function() {
                if (alert && alert.parentNode) {
                    const bsAlert = new bootstrap.Alert(alert);
                    bsAlert.close();
                }
            }, 5000);
        });
    },

    // Show custom notification
    show: function(message, type = 'info', duration = 5000) {
        const alertClass = {
            'success': 'alert-success',
            'error': 'alert-danger',
            'warning': 'alert-warning',
            'info': 'alert-info'
        }[type] || 'alert-info';

        const notification = document.createElement('div');
        notification.className = `alert ${alertClass} alert-dismissible fade show position-fixed`;
        notification.style.cssText = `
            top: 20px;
            right: 20px;
            z-index: 9999;
            min-width: 300px;
            box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.15);
        `;
        notification.innerHTML = `
            <div class="d-flex align-items-center">
                <i class="bi ${this.getAlertIcon(type)} me-2"></i>
                <span>${message}</span>
                <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert"></button>
            </div>
        `;

        document.body.appendChild(notification);

        // Auto remove after duration
        if (duration > 0) {
            setTimeout(() => {
                if (notification.parentNode) {
                    notification.remove();
                }
            }, duration);
        }

        return notification;
    },

    getAlertIcon: function(type) {
        const icons = {
            'success': 'bi-check-circle-fill',
            'error': 'bi-exclamation-triangle-fill',
            'warning': 'bi-exclamation-circle-fill',
            'info': 'bi-info-circle-fill'
        };
        return icons[type] || 'bi-info-circle-fill';
    }
};

// Search and Filter Functionality
OnlineLibrary.Search = {
    init: function() {
        this.setupInstantSearch();
        this.setupFilterToggles();
    },

    setupInstantSearch: function() {
        const searchInput = document.querySelector('.search-input');
        if (searchInput) {
            let timeoutId;

            searchInput.addEventListener('input', this.debounce(function(e) {
                const query = e.target.value.trim();
                if (query.length >= 2) {
                    OnlineLibrary.Search.performInstantSearch(query);
                }
            }, OnlineLibrary.config.debounceDelay));
        }
    },

    performInstantSearch: function(query) {
        // This could be extended to call an API endpoint for live search
        console.log('Performing search for:', query);

        // Highlight matching text in results
        this.highlightSearchTerms(query);
    },

    highlightSearchTerms: function(query) {
        const bookTitles = document.querySelectorAll('.book-title');
        const regex = new RegExp(`(${query})`, 'gi');

        bookTitles.forEach(title => {
            const originalText = title.textContent;
            const highlighted = originalText.replace(regex, '<mark>$1</mark>');
            title.innerHTML = highlighted;
        });
    },

    setupFilterToggles: function() {
        const filterToggles = document.querySelectorAll('.filter-toggle');
        filterToggles.forEach(toggle => {
            toggle.addEventListener('click', function() {
                const target = document.querySelector(this.dataset.target);
                if (target) {
                    target.classList.toggle('show');
                }
            });
        });
    },

    debounce: function(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }
};

// Book-related Functionality
OnlineLibrary.Books = {
    init: function() {
        this.setupBookCards();
        this.setupBookActions();
    },

    setupBookCards: function() {
        const bookCards = document.querySelectorAll('.book-card');

        bookCards.forEach(card => {
            // Add hover effects
            card.addEventListener('mouseenter', function() {
                this.style.transform = 'translateY(-5px)';
                this.style.boxShadow = '0 1rem 3rem rgba(0, 0, 0, 0.175)';
            });

            card.addEventListener('mouseleave', function() {
                this.style.transform = 'translateY(0)';
                this.style.boxShadow = '0 0.125rem 0.25rem rgba(0, 0, 0, 0.075)';
            });

            // Click to navigate (if no button clicked)
            card.addEventListener('click', function(e) {
                if (!e.target.closest('.btn') && !e.target.closest('.book-actions')) {
                    const link = this.querySelector('a[href*="/books/"]');
                    if (link) {
                        window.location.href = link.href;
                    }
                }
            });
        });
    },

    setupBookActions: function() {
        // Favorite functionality (for future implementation)
        const favoriteButtons = document.querySelectorAll('.btn-favorite');
        favoriteButtons.forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();

                const bookId = this.dataset.bookId;
                OnlineLibrary.Books.toggleFavorite(bookId, this);
            });
        });

        // Quick view functionality
        const quickViewButtons = document.querySelectorAll('.btn-quick-view');
        quickViewButtons.forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();

                const bookId = this.dataset.bookId;
                OnlineLibrary.Books.showQuickView(bookId);
            });
        });
    },

    toggleFavorite: async function(bookId, button) {
        try {
            const response = await fetch(`/api/books/${bookId}/favorite`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-CSRF-TOKEN': this.getCsrfToken()
                }
            });

            if (response.ok) {
                const data = await response.json();
                const icon = button.querySelector('i');

                if (data.isFavorited) {
                    icon.className = 'bi bi-heart-fill text-danger';
                    OnlineLibrary.Alerts.show('Книга добавлена в избранное', 'success');
                } else {
                    icon.className = 'bi bi-heart';
                    OnlineLibrary.Alerts.show('Книга удалена из избранного', 'info');
                }
            }
        } catch (error) {
            console.error('Error toggling favorite:', error);
            OnlineLibrary.Alerts.show('Ошибка при обновлении избранного', 'error');
        }
    },

    showQuickView: async function(bookId) {
        // This would typically fetch book details and show in a modal
        console.log('Quick view for book:', bookId);

        // Example modal implementation
        const modal = new bootstrap.Modal(document.getElementById('quickViewModal'));
        modal.show();
    },

    checkAvailability: async function(bookId) {
        try {
            const response = await fetch(`/api/books/${bookId}/availability`);
            if (response.ok) {
                return await response.json();
            }
        } catch (error) {
            console.error('Error checking availability:', error);
        }
        return { available: false };
    }
};

// Form Handling
OnlineLibrary.Forms = {
    init: function() {
        this.setupFormValidation();
        this.setupFileUploads();
        this.setupLoadingStates();
    },

    setupFormValidation: function() {
        const forms = document.querySelectorAll('form[needs-validation]');

        forms.forEach(form => {
            form.addEventListener('submit', function(e) {
                if (!form.checkValidity()) {
                    e.preventDefault();
                    e.stopPropagation();
                }

                form.classList.add('was-validated');
            });
        });
    },

    setupFileUploads: function() {
        const fileInputs = document.querySelectorAll('input[type="file"]');

        fileInputs.forEach(input => {
            input.addEventListener('change', function(e) {
                const file = e.target.files[0];
                if (file) {
                    this.validateFile(file);
                    this.updateFilePreview(file);
                }
            });
        });
    },

    validateFile: function(file) {
        const maxSize = 5 * 1024 * 1024; // 5MB
        const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'];

        if (file.size > maxSize) {
            OnlineLibrary.Alerts.show('Файл слишком большой. Максимальный размер: 5MB', 'error');
            return false;
        }

        if (!allowedTypes.includes(file.type)) {
            OnlineLibrary.Alerts.show('Недопустимый формат файла. Разрешены: JPG, PNG, GIF, WEBP', 'error');
            return false;
        }

        return true;
    },

    updateFilePreview: function(file) {
        const preview = document.querySelector('.file-preview');
        if (!preview) return;

        if (file.type.startsWith('image/')) {
            const reader = new FileReader();
            reader.onload = function(e) {
                preview.innerHTML = `<img src="${e.target.result}" class="img-thumbnail" style="max-height: 200px;">`;
            };
            reader.readAsDataURL(file);
        }
    },

    setupLoadingStates: function() {
        const forms = document.querySelectorAll('form');

        forms.forEach(form => {
            form.addEventListener('submit', function(e) {
                const submitBtn = this.querySelector('button[type="submit"]');
                if (submitBtn && !this.classList.contains('no-loading')) {
                    this.showLoadingState(submitBtn);
                }
            });
        });
    },

    showLoadingState: function(button) {
        const originalText = button.innerHTML;
        button.innerHTML = `
            <span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>
            Загрузка...
        `;
        button.disabled = true;

        // Store original content for potential reset
        button.dataset.originalContent = originalText;
    },

    resetLoadingState: function(button) {
        if (button.dataset.originalContent) {
            button.innerHTML = button.dataset.originalContent;
            button.disabled = false;
        }
    }
};

// UI Components
OnlineLibrary.UI = {
    init: function() {
        this.initTooltips();
        this.initMobileMenu();
        this.initSmoothScrolling();
        this.initBackToTop();
    },

    initTooltips: function() {
        const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
        const tooltipList = tooltipTriggerList.map(function(tooltipTriggerEl) {
            return new bootstrap.Tooltip(tooltipTriggerEl);
        });
    },

    initMobileMenu: function() {
        const navbarToggler = document.querySelector('.navbar-toggler');
        const navbarCollapse = document.querySelector('.navbar-collapse');

        if (navbarToggler && navbarCollapse) {
            navbarToggler.addEventListener('click', function() {
                navbarCollapse.classList.toggle('show');
            });

            // Close menu when clicking outside
            document.addEventListener('click', function(e) {
                if (!e.target.closest('.navbar') && navbarCollapse.classList.contains('show')) {
                    navbarCollapse.classList.remove('show');
                }
            });
        }
    },

    initSmoothScrolling: function() {
        const scrollLinks = document.querySelectorAll('a[href^="#"]');

        scrollLinks.forEach(link => {
            link.addEventListener('click', function(e) {
                e.preventDefault();

                const targetId = this.getAttribute('href');
                if (targetId === '#') return;

                const targetElement = document.querySelector(targetId);
                if (targetElement) {
                    targetElement.scrollIntoView({
                        behavior: 'smooth',
                        block: 'start'
                    });
                }
            });
        });
    },

    initBackToTop: function() {
        const backToTopButton = document.createElement('button');
        backToTopButton.innerHTML = '<i class="bi bi-chevron-up"></i>';
        backToTopButton.className = 'btn btn-primary back-to-top';
        backToTopButton.style.cssText = `
            position: fixed;
            bottom: 20px;
            right: 20px;
            z-index: 1000;
            width: 50px;
            height: 50px;
            border-radius: 50%;
            display: none;
            box-shadow: 0 2px 10px rgba(0,0,0,0.2);
        `;

        document.body.appendChild(backToTopButton);

        backToTopButton.addEventListener('click', function() {
            window.scrollTo({
                top: 0,
                behavior: 'smooth'
            });
        });

        window.addEventListener('scroll', this.debounce(function() {
            if (window.pageYOffset > 300) {
                backToTopButton.style.display = 'block';
            } else {
                backToTopButton.style.display = 'none';
            }
        }, 100));
    },

    toggleTheme: function() {
        const currentTheme = document.documentElement.getAttribute('data-bs-theme') || 'light';
        const newTheme = currentTheme === 'light' ? 'dark' : 'light';

        document.documentElement.setAttribute('data-bs-theme', newTheme);
        localStorage.setItem('theme', newTheme);

        OnlineLibrary.Alerts.show(`Тема изменена на ${newTheme === 'light' ? 'светлую' : 'тёмную'}`, 'info');
    }
};

// API Communication
OnlineLibrary.API = {
    async call(url, options = {}) {
        try {
            const config = {
                headers: {
                    'Content-Type': 'application/json',
                    'X-Requested-With': 'XMLHttpRequest',
                    ...options.headers
                },
                ...options
            };

            const response = await fetch(url, config);

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            } else {
                return await response.text();
            }
        } catch (error) {
            console.error('API call failed:', error);
            OnlineLibrary.Alerts.show('Ошибка при загрузке данных', 'error');
            throw error;
        }
    },

    getCsrfToken: function() {
        return document.querySelector('meta[name="_csrf"]')?.getAttribute('content') ||
               document.querySelector('input[name="_csrf"]')?.value;
    }
};

// Utility Functions
OnlineLibrary.Utils = {
    debounce: function(func, wait, immediate) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                timeout = null;
                if (!immediate) func(...args);
            };
            const callNow = immediate && !timeout;
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
            if (callNow) func(...args);
        };
    },

    throttle: function(func, limit) {
        let inThrottle;
        return function(...args) {
            if (!inThrottle) {
                func.apply(this, args);
                inThrottle = true;
                setTimeout(() => inThrottle = false, limit);
            }
        };
    },

    formatDate: function(dateString) {
        const options = {
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            timeZone: 'UTC'
        };
        return new Date(dateString).toLocaleDateString('ru-RU', options);
    },

    truncateText: function(text, maxLength) {
        if (text.length <= maxLength) return text;
        return text.substr(0, maxLength) + '...';
    },

    sanitizeHTML: function(str) {
        const temp = document.createElement('div');
        temp.textContent = str;
        return temp.innerHTML;
    }
};

// Image Handling
OnlineLibrary.Images = {
    init: function() {
        this.setupLazyLoading();
        this.setupErrorHandling();
    },

    setupLazyLoading: function() {
        if ('IntersectionObserver' in window) {
            const imageObserver = new IntersectionObserver((entries, observer) => {
                entries.forEach(entry => {
                    if (entry.isIntersecting) {
                        const img = entry.target;
                        img.src = img.dataset.src;
                        img.classList.remove('lazy');
                        imageObserver.unobserve(img);
                    }
                });
            });

            document.querySelectorAll('img.lazy').forEach(img => {
                imageObserver.observe(img);
            });
        }
    },

    setupErrorHandling: function() {
        document.addEventListener('error', function(e) {
            if (e.target.tagName === 'IMG') {
                e.target.src = '/images/covers/default-cover.jpg';
                e.target.alt = 'Изображение не найдено';
            }
        }, true);
    }
};

// Pagination and Infinite Scroll
OnlineLibrary.Pagination = {
    init: function() {
        this.setupInfiniteScroll();
        this.setupLoadMore();
    },

    setupInfiniteScroll: function() {
        let isLoading = false;

        window.addEventListener('scroll', OnlineLibrary.Utils.throttle(function() {
            if (isLoading) return;

            const scrollTop = window.pageYOffset;
            const windowHeight = window.innerHeight;
            const bodyHeight = document.body.offsetHeight;

            if (scrollTop + windowHeight >= bodyHeight - 100) {
                isLoading = true;
                OnlineLibrary.Pagination.loadNextPage();
            }
        }, 200));
    },

    setupLoadMore: function() {
        const loadMoreBtn = document.querySelector('.load-more-btn');
        if (loadMoreBtn) {
            loadMoreBtn.addEventListener('click', function() {
                OnlineLibrary.Pagination.loadNextPage();
            });
        }
    },

    loadNextPage: async function() {
        const currentPage = parseInt(document.querySelector('[data-current-page]')?.dataset.currentPage || 0);
        const totalPages = parseInt(document.querySelector('[data-total-pages]')?.dataset.totalPages || 1);

        if (currentPage >= totalPages - 1) return;

        try {
            const nextPage = currentPage + 1;
            const url = new URL(window.location.href);
            url.searchParams.set('page', nextPage);

            const response = await OnlineLibrary.API.call(url.toString());

            // This would typically append new content to the page
            console.log('Loaded page:', nextPage);

        } catch (error) {
            console.error('Error loading next page:', error);
        }
    }
};

// Initialize application when DOM is ready
document.addEventListener('DOMContentLoaded', function() {
    OnlineLibrary.init();
});

// Export for potential module usage
if (typeof module !== 'undefined' && module.exports) {
    module.exports = OnlineLibrary;
}

// Global error handler
window.addEventListener('error', function(e) {
    console.error('Global error:', e.error);
});

// Unhandled promise rejection handler
window.addEventListener('unhandledrejection', function(e) {
    console.error('Unhandled promise rejection:', e.reason);
});