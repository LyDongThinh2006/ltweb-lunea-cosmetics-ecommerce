(() => {
    const form = document.querySelector('[data-statistics-form]');
    if (!form) return;

    const download = document.querySelector('[data-csv-download]');
    const preview = document.querySelector('[data-csv-preview]');
    const csvStatus = document.querySelector('[data-csv-status]');
    const dateRange = document.querySelector('[data-date-range]');
    const options = [...document.querySelectorAll('[data-report-option]')];
    const metricButtons = [...document.querySelectorAll('[name="chooseMetric"]')];
    const restoreKey = 'lunea:statistics:focus';

    function setCsvStatus(message) {
        if (!csvStatus) return;
        csvStatus.textContent = message;
        csvStatus.hidden = false;
    }

    let pendingDates = false;
    if (dateRange) {
        const from = dateRange.querySelector('#ls-from');
        const to = dateRange.querySelector('#ls-to');
        const original = [from.defaultValue, to.defaultValue];
        const apply = dateRange.querySelector('[data-range-apply]');
        const cancel = dateRange.querySelector('[data-range-cancel]');
        const error = dateRange.querySelector('#ls-date-error');
        const pending = dateRange.querySelector('[data-range-pending]');

        function updateDates() {
            const values = [from.value, to.value];
            const dirty = values.some((value, index) => value !== original[index]);
            let message = '';
            if (!values[0] || !values[1]) {
                message = 'Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.';
            } else if (from.valueAsNumber > to.valueAsNumber) {
                message = 'Ngày bắt đầu phải không muộn hơn ngày kết thúc.';
            } else if ((to.valueAsNumber - from.valueAsNumber) / 86400000 >= 366) {
                message = 'Chọn khoảng thời gian tối đa 366 ngày để hiển thị báo cáo.';
            }
            pendingDates = dirty || Boolean(message);
            [from, to].forEach((input, index) => {
                input.setAttribute('aria-invalid', String(Boolean(message)));
                const date = values[index].split('-');
                dateRange.querySelector('[data-date-readout="' + input.id + '"]').textContent =
                    values[index] ? date.reverse().join('/') : 'dd/mm/yyyy';
            });
            error.textContent = message;
            error.hidden = !message;
            pending.hidden = !dirty || Boolean(message);
            apply.disabled = !dirty || Boolean(message);
            cancel.hidden = !dirty;
            metricButtons.forEach(button => { button.disabled = pendingDates; });
            options.forEach(select => { select.disabled = pendingDates; });
            if (download) {
                download.setAttribute('aria-disabled', String(pendingDates));
                if (pendingDates) download.tabIndex = -1;
                else download.removeAttribute('tabindex');
            }
            if (preview) preview.hidden = pendingDates;
            if (csvStatus && dirty) csvStatus.hidden = true;
        }

        [from, to].forEach(input => {
            input.addEventListener('input', updateDates);
            input.addEventListener('keydown', event => {
                if (event.key !== 'Enter') return;
                event.preventDefault();
                if (!apply.disabled) form.requestSubmit(apply);
            });
        });
        cancel.addEventListener('click', () => {
            [from.value, to.value] = original;
            updateDates();
            from.focus();
        });
        updateDates();
    }

    function rememberFocus(control) {
        try {
            sessionStorage.setItem(restoreKey, JSON.stringify({
                top: window.scrollY, name: control.name, value: control.value
            }));
        } catch {
            // The form remains usable if browser storage is disabled.
        }
    }

    try {
        const restore = JSON.parse(sessionStorage.getItem(restoreKey));
        sessionStorage.removeItem(restoreKey);
        if (restore) {
            const control = [...options, ...metricButtons]
                .find(element => element.name === restore.name && element.value === restore.value);
            control?.focus({preventScroll: true});
            window.scrollTo(0, restore.top);
        }
    } catch {
        // Focus falls back to normal page navigation.
    }

    options.forEach(select => select.addEventListener('change', () => {
        if (pendingDates) return;
        rememberFocus(select);
        form.requestSubmit();
    }));
    form.addEventListener('submit', event => {
        const button = event.submitter;
        if (button?.name === 'choosePreset' && button.getAttribute('aria-pressed') === 'true') {
            event.preventDefault();
            return;
        }
        if (button?.name === 'chooseMetric') rememberFocus(button);
        if (pendingDates && button?.name !== 'choosePreset' && !button?.hasAttribute('data-range-apply')) {
            event.preventDefault();
        }
    });

    if (download && preview) {
        const textarea = preview.querySelector('textarea');
        const copy = preview.querySelector('[data-csv-copy]');
        download.addEventListener('click', event => {
            if (pendingDates) {
                event.preventDefault();
                return;
            }
            setCsvStatus('Đã gửi yêu cầu tải CSV. Nếu trình duyệt không tải tệp, dùng Xem nội dung CSV bên dưới.');
        });
        preview.addEventListener('toggle', async () => {
            if (!preview.open || textarea.value || pendingDates || preview.dataset.loading) return;
            preview.dataset.loading = 'true';
            try {
                const response = await fetch(download.href, {headers: {Accept: 'text/csv'}});
                if (!response.ok || !response.headers.get('Content-Type')?.startsWith('text/csv')) {
                    throw new Error('CSV unavailable');
                }
                textarea.value = await response.text();
                copy.disabled = false;
            } catch {
                setCsvStatus('Không thể tải nội dung CSV. Hãy thử xuất CSV hoặc tải lại trang.');
            } finally {
                delete preview.dataset.loading;
            }
        });
        textarea.addEventListener('focus', () => textarea.select());
        copy.addEventListener('click', async () => {
            try {
                await navigator.clipboard.writeText(textarea.value);
                setCsvStatus('Đã sao chép nội dung CSV.');
            } catch {
                textarea.focus();
                textarea.select();
                setCsvStatus('Nội dung CSV đã được chọn để sao chép thủ công.');
            }
        });
    }

    const graph = document.querySelector('[data-stat-chart]');
    if (!graph) return;
    const svg = graph.querySelector('svg');
    const tooltip = graph.querySelector('.ls-chart-tooltip');
    const points = [...document.querySelectorAll('[data-chart-value]')].map(row => ({
        value: Number(row.dataset.chartValue),
        label: row.dataset.chartLabel,
        range: row.dataset.chartRange,
        days: row.dataset.chartDays,
        partial: row.dataset.partial === 'true'
    }));
    if (!points.length) return;

    const money = graph.dataset.money === 'true';
    const daily = graph.dataset.daily === 'true';
    const format = new Intl.NumberFormat('vi-VN', {maximumFractionDigits: 2});
    const svgNs = 'http://www.w3.org/2000/svg';
    let current = -1;
    let coordinates = [];
    let cursor;
    let activeDot;

    function shape(tag, attrs, content) {
        const element = document.createElementNS(svgNs, tag);
        for (const [key, value] of Object.entries(attrs)) element.setAttribute(key, value);
        if (content !== undefined) element.textContent = content;
        return element;
    }

    function axisLabel(value) {
        if (money && value >= 1000000) return format.format(value / 1000000) + ' tr';
        if (money && value >= 1000) return format.format(value / 1000) + ' nghìn';
        return format.format(value);
    }

    function showPoint(index) {
        current = index;
        const [x, y] = coordinates[index];
        const point = points[index];
        cursor.setAttribute('x1', x);
        cursor.setAttribute('x2', x);
        cursor.removeAttribute('visibility');
        activeDot.setAttribute('cx', x);
        activeDot.setAttribute('cy', y);
        activeDot.removeAttribute('visibility');
        const label = document.createElement('strong');
        label.textContent = point.range + ' · ' + point.days + ' ngày' + (point.partial ? ' (chưa trọn nhóm)' : '');
        const value = document.createElement('div');
        value.textContent = format.format(point.value) + (money ? ' ₫' : ' đơn');
        tooltip.replaceChildren(label, value);
        tooltip.hidden = false;
        tooltip.style.left = Math.max(0, Math.min(x + 10, graph.clientWidth - tooltip.offsetWidth)) + 'px';
        tooltip.style.top = Math.max(0, y - tooltip.offsetHeight - 8) + 'px';
        svg.setAttribute('aria-label', label.textContent + ': ' + value.textContent);
    }

    function hidePoint() {
        current = -1;
        cursor?.setAttribute('visibility', 'hidden');
        activeDot?.setAttribute('visibility', 'hidden');
        tooltip.hidden = true;
        svg.setAttribute('aria-label', money ? 'Doanh thu theo kỳ' : 'Số đơn theo kỳ');
    }

    function renderChart() {
        const width = graph.clientWidth;
        const height = graph.clientHeight;
        if (width < 75 || height === 0) return;
        const left = 60;
        const right = width - 8;
        const top = 10;
        const bottom = height - 30;
        const maximum = Math.max(1, ...points.map(point => point.value));
        const rawStep = maximum / 4;
        const power = 10 ** Math.floor(Math.log10(rawStep));
        const multiple = [1, 2, 2.5, 5, 10].find(value => value * power >= rawStep);
        const step = !money && !daily ? Math.max(1, Math.ceil(multiple * power)) : multiple * power;
        const ticks = Math.ceil(maximum / step);
        const end = ticks * step;
        const marks = document.createDocumentFragment();
        const gradient = shape('linearGradient', {id: 'ls-area-fill', x1: 0, y1: 0, x2: 0, y2: 1});
        gradient.append(shape('stop', {offset: '0%', 'stop-color': '#7863A5', 'stop-opacity': '.26'}),
            shape('stop', {offset: '100%', 'stop-color': '#E9E0F5', 'stop-opacity': '.16'}));
        const defs = shape('defs', {});
        defs.append(gradient);
        marks.append(defs);
        for (let index = 0; index <= ticks; index++) {
            const y = bottom - (bottom - top) * index / ticks;
            marks.append(shape('line', {x1: left, x2: right, y1: y, y2: y, stroke: '#E5DFEB', 'stroke-dasharray': '4 5'}),
                shape('text', {x: left - 8, y, dy: '.32em', 'text-anchor': 'end'}, axisLabel(index * step)));
        }
        coordinates = points.map((point, index) => [
            points.length === 1 ? (left + right) / 2 : left + (right - left) * index / (points.length - 1),
            bottom - (bottom - top) * point.value / end
        ]);
        const path = coordinates.map(([x, y], index) => (index ? 'L' : 'M') + x + ',' + y).join(' ');
        marks.append(
            shape('path', {d: path + ' L' + coordinates.at(-1)[0] + ',' + bottom + ' L' + coordinates[0][0] + ',' + bottom + ' Z',
                fill: 'url(#ls-area-fill)'}),
            shape('path', {d: path, fill: 'none', stroke: '#7863A5', 'stroke-width': 2.5})
        );
        const labelInterval = Math.max(1, Math.ceil((points.length - 1) * 55 / (right - left)));
        coordinates.forEach(([x, y], index) => {
            if (index === points.length - 1 || (index % labelInterval === 0 && index < points.length - labelInterval)) {
                marks.append(shape('text', {x: Math.min(x, width - 14), y: bottom + 23, 'text-anchor': 'middle'}, points[index].label));
            }
            if (points.length <= 8) marks.append(shape('circle', {cx: x, cy: y, r: 3, fill: '#7863A5'}));
        });
        cursor = shape('line', {y1: top, y2: bottom, stroke: '#B5A6D2', 'stroke-dasharray': '4 4', visibility: 'hidden'});
        activeDot = shape('circle', {r: 5, fill: '#554477', stroke: '#fff', 'stroke-width': 2, visibility: 'hidden'});
        marks.append(cursor, activeDot);
        svg.setAttribute('viewBox', '0 0 ' + width + ' ' + height);
        svg.replaceChildren(marks);
        if (current >= 0) showPoint(current);
    }

    svg.setAttribute('tabindex', '0');
    svg.addEventListener('pointermove', event => {
        const x = event.clientX - svg.getBoundingClientRect().left;
        let closest = 0;
        coordinates.forEach(([pointX], index) => {
            if (Math.abs(pointX - x) < Math.abs(coordinates[closest][0] - x)) closest = index;
        });
        if (coordinates.length && current !== closest) showPoint(closest);
    });
    svg.addEventListener('pointerleave', hidePoint);
    svg.addEventListener('blur', hidePoint);
    svg.addEventListener('keydown', event => {
        const movement = {ArrowLeft: -1, ArrowRight: 1}[event.key];
        if (movement && coordinates.length) {
            event.preventDefault();
            showPoint(Math.min(points.length - 1, Math.max(0, current + movement)));
        } else if (event.key === 'Escape') {
            hidePoint();
        }
    });
    new ResizeObserver(renderChart).observe(graph);
    renderChart();
})();
