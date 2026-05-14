(function () {
    const countSource = document.querySelector('[data-count-source]');
    const wordCount = document.getElementById('word-count');

    function countWords(text) {
        const trimmed = (text || '').trim();
        return trimmed ? trimmed.split(/\s+/).length : 0;
    }

    if (countSource && wordCount) {
        const updateCount = () => {
            wordCount.textContent = String(countWords(countSource.value));
        };
        countSource.addEventListener('input', updateCount);
        updateCount();
    }

    const form = document.querySelector('[data-project-form]');
    const autosaveStatus = document.getElementById('autosave-status');

    if (form && form.dataset.projectId) {
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
        let timer;

        const setStatus = (message) => {
            if (autosaveStatus) {
                autosaveStatus.textContent = message;
            }
        };

        const collect = () => ({
            id: Number(form.dataset.projectId),
            title: form.querySelector('[name="title"]')?.value || '',
            theme: form.querySelector('[name="theme"]')?.value || '',
            type: form.querySelector('[name="type"]')?.value || 'ARTICLE',
            mainText: form.querySelector('[name="mainText"]')?.value || '',
            objectives: form.querySelector('[name="objectives"]')?.value || '',
            methodology: form.querySelector('[name="methodology"]')?.value || '',
            references: form.querySelector('[name="references"]')?.value || ''
        });

        const autosave = async () => {
            setStatus('Salvando automaticamente...');
            const headers = { 'Content-Type': 'application/json' };
            if (csrfHeader && csrfToken) {
                headers[csrfHeader] = csrfToken;
            }

            try {
                const response = await fetch(`/projects/${form.dataset.projectId}/autosave`, {
                    method: 'POST',
                    headers,
                    body: JSON.stringify(collect())
                });

                if (!response.ok) {
                    throw new Error('Falha no autosave');
                }

                setStatus('Autosave concluído.');
            } catch (error) {
                setStatus('Autosave falhou. Use o botão Salvar.');
            }
        };

        form.addEventListener('input', () => {
            window.clearTimeout(timer);
            timer = window.setTimeout(autosave, 1500);
        });
    }

    if ('serviceWorker' in navigator) {
        window.addEventListener('load', () => {
            navigator.serviceWorker.register('/service-worker.js').catch(() => undefined);
        });
    }
})();
