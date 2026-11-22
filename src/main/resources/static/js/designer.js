(() => {
    const canvas = document.getElementById('roomCanvas');
    if (!canvas) return;

    let items = [];
    let selected = null;
    let drag = null;
    let currentDesignId = document.getElementById('existingDesignId')?.value || '';
    let roomImageUrl = '';
    const wallInput = document.getElementById('wallColor');
    const titleInput = document.getElementById('designTitle');
    const roomInput = document.getElementById('roomType');
    const message = document.getElementById('saveMessage');
    const palette = {
        Sofa: '#8c6f60', Bed: '#b7a4a0', Table: '#a47b55',
        Chair: '#71877a', Plant: '#6d8b63', Rug: '#c98e78',
        Lamp: '#d2b36c', Wardrobe: '#8c7567', Desk: '#9a8f80'
    };

    function render() {
        canvas.innerHTML = '';
        items.forEach((item, index) => {
            const el = document.createElement('button');
            el.type = 'button';
            el.className = 'furniture' + (selected === index ? ' selected' : '');
            el.textContent = item.label || item.name;
            el.style.left = item.x + '%';
            el.style.top = item.y + '%';
            el.style.background = palette[item.name] || '#888';
            el.setAttribute('aria-label', item.name + ', movable furniture item');
            el.addEventListener('pointerdown', event => {
                event.preventDefault();
                selected = index;
                drag = { pointerId: event.pointerId, startX: event.clientX, startY: event.clientY, x: item.x, y: item.y };
                el.setPointerCapture(event.pointerId);
                el.classList.add('selected');
            });
            el.addEventListener('pointermove', event => {
                if (!drag || drag.pointerId !== event.pointerId || selected !== index) return;
                const rect = canvas.getBoundingClientRect();
                item.x = Math.max(0, Math.min(85, drag.x + (event.clientX - drag.startX) / rect.width * 100));
                item.y = Math.max(0, Math.min(85, drag.y + (event.clientY - drag.startY) / rect.height * 100));
                el.style.left = item.x + '%';
                el.style.top = item.y + '%';
            });
            el.addEventListener('pointerup', () => { drag = null; });
            el.addEventListener('pointercancel', () => { drag = null; });
            el.addEventListener('click', () => { selected = index; render(); });
            canvas.appendChild(el);
        });
    }

    document.querySelectorAll('.tool-btn').forEach(button => button.addEventListener('click', () => {
        items.push({ name: button.dataset.item, x: 15 + Math.random() * 55, y: 15 + Math.random() * 55 });
        selected = items.length - 1;
        render();
    }));

    document.getElementById('addCatalogueProduct')?.addEventListener('click', () => {
        const select = document.getElementById('catalogueProduct');
        const option = select?.selectedOptions?.[0];
        if (!option || !option.value) { message.textContent = 'Choose a catalogue item first.'; return; }
        const product = { productId: Number(option.value), name: option.dataset.name || option.textContent,
            label: option.dataset.name || option.textContent, category: option.dataset.category || '',
            price: Number(option.dataset.price || 0), x: 15 + Math.random() * 55, y: 15 + Math.random() * 55 };
        items.push(product); selected = items.length - 1; render();
        message.textContent = product.label + ' added to your room.';
    });

    wallInput.addEventListener('input', () => { canvas.style.backgroundColor = wallInput.value; });

    document.getElementById('uploadRoomImage')?.addEventListener('click', async () => {
        const file = document.getElementById('roomImageFile')?.files?.[0];
        if (!file) { message.textContent = 'Choose a room picture first.'; return; }
        const form = new FormData(); form.append('image', file);
        try {
            const response = await fetch('/api/uploads/room-image', { method: 'POST', body: form,
                headers: { 'X-CSRF-TOKEN': document.querySelector('meta[name=csrf-token]')?.content || '' } });
            const result = await response.json();
            if (!response.ok) throw new Error(result.message || 'Upload failed.');
            roomImageUrl = result.imageUrl;
            canvas.style.backgroundImage = `url('${roomImageUrl}')`;
            canvas.style.backgroundSize = 'cover'; canvas.style.backgroundPosition = 'center';
            message.textContent = result.message + ' Save your design to keep it with this room.';
        } catch (error) { message.textContent = error.message || 'Could not upload the room picture.'; }
    });
    document.getElementById('clearRoom').addEventListener('click', () => {
        if (!confirm('Remove all furniture from this room?')) return;
        items = []; selected = null; render();
    });

    document.addEventListener('keydown', event => {
        if ((event.key === 'Delete' || event.key === 'Backspace') &&
            selected !== null && !['INPUT', 'TEXTAREA', 'SELECT'].includes(document.activeElement.tagName)) {
            items.splice(selected, 1); selected = null; render();
        }
    });

    async function loadExistingDesign() {
        if (!currentDesignId) return;
        try {
            const response = await fetch('/api/designs/' + encodeURIComponent(currentDesignId));
            if (!response.ok) throw new Error('Unable to load design');
            const saved = await response.json();
            const data = JSON.parse(saved.designJson || '{}');
            titleInput.value = saved.title || data.title || 'My room design';
            roomInput.value = saved.roomType || data.roomType || 'Living Room';
            if (data.wallColor) { wallInput.value = data.wallColor; canvas.style.backgroundColor = data.wallColor; }
            if (data.roomImageUrl) { roomImageUrl = data.roomImageUrl; canvas.style.backgroundImage = `url('${data.roomImageUrl}')`; canvas.style.backgroundSize = 'cover'; canvas.style.backgroundPosition = 'center'; }
            items = Array.isArray(data.items) ? data.items : [];
            selected = null; render();
            message.textContent = 'Saved design loaded. Make changes and save to update it.';
        } catch (error) {
            message.textContent = 'Could not load this design. Please sign in with the account that saved it.';
        }
    }

    document.getElementById('saveDesign').addEventListener('click', async () => {
        const payload = { title: titleInput.value.trim() || 'My room design',
            roomType: roomInput.value, wallColor: wallInput.value, roomImageUrl, items };
        try {
            const response = await fetch(currentDesignId ? '/api/designs/' + encodeURIComponent(currentDesignId) : '/api/designs', {
                method: currentDesignId ? 'PUT' : 'POST',
                headers: { 'Content-Type': 'application/json', 'X-CSRF-TOKEN': document.querySelector('meta[name=csrf-token]')?.content || '' },
                body: JSON.stringify(payload)
            });
            const data = await response.json();
            if (!response.ok) throw new Error(data.message || 'Save failed');
            if (data.ok && data.id) {
                currentDesignId = String(data.id);
                document.getElementById('existingDesignId').value = currentDesignId;
                message.textContent = data.message + ' You can find it in My designs.';
            } else {
                message.textContent = data.message || 'Please sign in before saving.';
            }
        } catch (error) {
            message.textContent = error.message || 'Could not save. Please try again.';
        }
    });

    canvas.style.backgroundColor = wallInput.value;
    render();
    loadExistingDesign();
})();