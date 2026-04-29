// ============================================
// СОСТОЯНИЕ
// ============================================
const API = 'http://localhost:8080/api/signals/build';
let activeSignal = 'harmonic';
let activeDecorators = [];  // [{type, label, icon, ...}]
let showSteps = false;

const decoratorDefs = [
    {type: 'lowpass', label: 'Фильтр НЧ', icon: '🔇'},
    {type: 'amplify', label: 'Усиление ×2', icon: '📢', params: {factor: 2}},
    {type: 'attenuate', label: 'Ослабление ×0.3', icon: '🔉', params: {factor: 0.3}},
    {type: 'envelope', label: 'Затухание', icon: '📉'},
    {type: 'quantize', label: 'Квантование', icon: '🔢'},
    {type: 'clip', label: 'Ограничение ±1.5', icon: '✂️'},
    {type: 'rectify', label: 'Выпрямление |s|', icon: '-'},
    {type: 'shift', label: 'Сдвиг +1', icon: '↕️'},
    {type: 'noise', label: 'Шум', icon: '∼'},
    {type: 'derivative', label: 'Производная', icon: "📐"},
    {type: 'integral', label: 'Интеграл', icon: "∫"},
];

// ============================================
// ИНИЦИАЛИЗАЦИЯ UI
// ============================================
function init() {
    // Кнопки сигналов
    document.querySelectorAll('#signalSelector button').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('#signalSelector button').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            activeSignal = btn.dataset.signal;
            document.getElementById('signalFormula').textContent = getFormula(activeSignal);
            buildAndPlot();
        });
    });

    // Кнопки декораторов
    const list = document.getElementById('decoratorList');
    decoratorDefs.forEach(def => {
        const btn = document.createElement('button');
        btn.className = 'decorator-btn';
        btn.textContent = `${def.icon} ${def.label}`;
        btn.dataset.type = def.type;
        btn.addEventListener('click', () => toggleDecorator(def));
        list.appendChild(btn);
    });

    // Чекбокс шагов
    document.getElementById('showSteps').addEventListener('change', function() {
        showSteps = this.checked;
        buildAndPlot();
    });

    // Первая отрисовка
    buildAndPlot();
}

function getFormula(type) {
    const formulas = {
        harmonic: 's(t) = sin(2πt) + 0.5·sin(6πt) + 0.3·sin(10πt)',
        square: 's(t) = sign(sin(2πt))',
        sawtooth: 's(t) = 2·(t - floor(t + 0.5))',
        chirp: 's(t) = sin(2π·t·(1 + |t|))'
    };
    return formulas[type] || '';
}

// ============================================
// УПРАВЛЕНИЕ ДЕКОРАТОРАМИ
// ============================================
function toggleDecorator(def) {
    const index = activeDecorators.findIndex(d => d.type === def.type);

    if (index === -1) {
        activeDecorators.push({...def});
    } else {
        activeDecorators.splice(index, 1);
    }

    updateDecoratorButtons();
    updateChainDisplay();
    buildAndPlot();
}

function updateDecoratorButtons() {
    document.querySelectorAll('.decorator-btn').forEach(btn => {
        const type = btn.dataset.type;
        const index = activeDecorators.findIndex(d => d.type === type);

        if (index !== -1) {
            btn.classList.add('active');
            let badge = btn.querySelector('.badge');
            if (!badge) {
                badge = document.createElement('span');
                badge.className = 'badge';
                btn.appendChild(badge);
            }
            badge.textContent = index + 1;
        } else {
            btn.classList.remove('active');
            const badge = btn.querySelector('.badge');
            if (badge) badge.remove();
        }
    });
}

function updateChainDisplay() {
    const div = document.getElementById('chainDisplay');

    if (activeDecorators.length === 0) {
        div.innerHTML = '<span class="chain-empty">Нет активных декораторов</span>';
        return;
    }

    let html = '<span style="color:#888;">s(t)</span>';
    activeDecorators.forEach(d => {
        html += ` <span class="chain-arrow">→</span> `;
        html += `<span class="chain-item">${d.icon} ${d.label}</span>`;
    });
    html += ` <span class="chain-arrow">→</span> <span style="color:#e74c3c;font-weight:bold;">Результат</span>`;

    div.innerHTML = html;
}

// ============================================
// API ЗАПРОС И ОТРИСОВКА
// ============================================
async function buildAndPlot() {
    const request = {
        signalType: activeSignal,
        tMin: -3,
        tMax: 3,
        points: 300,
        decorators: activeDecorators.map(d => {
            const obj = {type: d.type};
            if (d.params) Object.assign(obj, d.params);
            return obj;
        }),
        showSteps: showSteps
    };

    try {
        const response = await fetch(API, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(request)
        });

        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        const data = await response.json();
        renderPlot(data);
        updateStats(data);

    } catch (error) {
        console.error('Ошибка API:', error);
        // Локальный рендеринг если бэкенд недоступен
        renderLocalPlot();
    }
}

function renderPlot(data) {
    const traces = data.plots.map(p => ({
        x: p.x,
        y: p.y,
        name: p.name,
        line: {
            dash: p.lineStyle === 'dot' ? 'dot' : 'solid',
            width: p.lineStyle === 'bold' ? 3.5 : p.lineStyle === 'dot' ? 1.5 : 1.5,
            color: p.color
        },
        opacity: p.opacity
    }));

    const layout = {
        title: {
            text: activeDecorators.length === 0
                ? `Исходный сигнал: ${data.signalFormula}`
                : `Композиция ${activeDecorators.length} декораторов`,
            font: {size: 16, color: '#e0e0e0'}
        },
        xaxis: {title: 't', gridcolor: '#2a2a4a', zeroline: false, titlefont: {color: '#aaa'}, tickfont: {color: '#aaa'}},
        yaxis: {title: 'Амплитуда', range: [-3.5, 3.5], gridcolor: '#2a2a4a', zerolinecolor: '#444', titlefont: {color: '#aaa'}, tickfont: {color: '#aaa'}},
        paper_bgcolor: '#1a1a2e',
        plot_bgcolor: '#1a1a2e',
        showlegend: true,
        legend: {orientation: 'h', y: -0.25, font: {color: '#aaa', size: 11}},
        hovermode: 'closest',
        margin: {t: 50, r: 20, b: 80, l: 50}
    };

    Plotly.newPlot('plot', traces, layout, {
        responsive: true,
        displayModeBar: true,
        modeBarButtonsToRemove: ['lasso2d', 'select2d'],
        displaylogo: false
    });
}

//function renderLocalPlot() {
//    // Заглушка если бэкенд не запущен
//    const tMin = -3, tMax = 3, points = 300;
//    const t = Array.from({length: points}, (_, i) => tMin + (i / (points - 1)) * (tMax - tMin));
//
//    let signal = (x) => Math.sin(2*Math.PI*x) + 0.5*Math.sin(6*Math.PI*x) + 0.3*Math.sin(10*Math.PI*x);
//
//    const traces = [{
//        x: t, y: t.map(signal),
//        name: 'Исходный (без бэкенда)',
//        line: {dash: 'dot', width: 1.5, color: '#888'}
//    }];
//
//    Plotly.newPlot('plot', traces, {
//        title: {text: '⚠️ Бэкенд недоступен — локальный рендеринг', font: {color: '#f39c12'}},
//        paper_bgcolor: '#1a1a2e',
//        plot_bgcolor: '#1a1a2e',
//        xaxis: {gridcolor: '#2a2a4a'},
//        yaxis: {gridcolor: '#2a2a4a', range: [-3.5, 3.5]}
//    }, {responsive: true});
//
//    document.getElementById('decoratorCount').textContent = '—';
//    document.getElementById('maxAmplitude').textContent = '—';
//}

function updateStats(data) {
    document.getElementById('decoratorCount').textContent = data.decoratorCount;
    document.getElementById('maxAmplitude').textContent = data.maxAmplitude.toFixed(2);
}

function resetAll() {
    activeDecorators = [];
    document.getElementById('showSteps').checked = false;
    showSteps = false;
    updateDecoratorButtons();
    updateChainDisplay();
    buildAndPlot();
}

// ============================================
// ЗАПУСК
// ============================================
init();