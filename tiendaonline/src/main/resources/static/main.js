document.addEventListener('DOMContentLoaded', () => {

    // URL de la API (asegúrate que coincida con el puerto de Spring)
    const API_URL = 'http://localhost:8080/api/productos';

    const form = document.getElementById('producto-form');
    const tbody = document.getElementById('productos-tbody');
    const productoIdInput = document.getElementById('producto-id');
    const btnCancelar = document.getElementById('btn-cancelar');

    // --- 1. FUNCIÓN PARA CARGAR TODOS LOS PRODUCTOS (GET) ---
    async function cargarProductos() {
        try {
            const response = await fetch(API_URL);
            if (!response.ok) {
                 throw new Error(`Error HTTP: ${response.status}`);
            }
            const productos = await response.json();
            
            tbody.innerHTML = ''; // Limpia la tabla
            productos.forEach(producto => {
                const tr = document.createElement('tr');
                // Formatea el precio a 2 decimales
                const precioFormateado = producto.precio ? `$${Number(producto.precio).toFixed(2)}` : 'N/A';
                
                tr.innerHTML = `
                    <td>${producto.id}</td>
                    <td>${producto.nombre}</td>
                    <td>${producto.sku}</td>
                    <td>${precioFormateado}</td>
                    <td>${producto.vencimiento || 'N/A'}</td>
                    <td>${producto.categoria || 'N/A'}</td>
                    <td>
                        <button class="edit" data-id="${producto.id}">Editar</button>
                        <button class="delete" data-id="${producto.id}">Eliminar</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        } catch (error) {
            console.error('Error al cargar productos:', error);
            tbody.innerHTML = `<tr><td colspan="7">Error al cargar datos. Asegúrate de que el backend esté corriendo.</td></tr>`;
        }
    }

    // --- 2. FUNCIÓN PARA CREAR (POST) O ACTUALIZAR (PUT) ---
    form.addEventListener('submit', async (e) => {
        e.preventDefault(); 

        const productoId = productoIdInput.value;

        const producto = {
            nombre: document.getElementById('nombre').value,
            sku: document.getElementById('sku').value,
            descripcion: document.getElementById('descripcion').value,
            precio: document.getElementById('precio').value,
            // Maneja la fecha de vencimiento: si está vacía, envía null
            vencimiento: document.getElementById('vencimiento').value || null, 
            categoria: document.getElementById('categoria').value,
        };
        
        // Validar que la fecha no sea un string vacío
        if (producto.vencimiento === "") {
            producto.vencimiento = null;
        }

        const esActualizacion = !!productoId;
        const method = esActualizacion ? 'PUT' : 'POST';
        const url = esActualizacion ? `${API_URL}/${productoId}` : API_URL;

        try {
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(producto),
            });

            if (!response.ok) {
                // Intenta leer el mensaje de error del backend (ej. SKU duplicado)
                const errorData = await response.text();
                throw new Error(errorData || 'Error al guardar el producto');
            }

            limpiarFormulario();
            await cargarProductos(); // Recarga la lista

        } catch (error) {
            console.error('Error al guardar:', error);
            alert(`Error al guardar: ${error.message}`);
        }
    });

    // --- 3. FUNCIONES PARA EDITAR (GET por ID) Y ELIMINAR (DELETE) ---
    tbody.addEventListener('click', async (e) => {
        
        // Clic en botón Eliminar
        if (e.target.classList.contains('delete')) {
            const id = e.target.dataset.id;
            // Usamos confirm() por simplicidad para el parcial
            if (confirm(`¿Seguro que quieres eliminar el producto ID ${id}?`)) {
                try {
                    const response = await fetch(`${API_URL}/${id}`, {
                        method: 'DELETE',
                    });
                    
                    if (!response.ok) {
                         const errorData = await response.text();
                         throw new Error(errorData || 'Error al eliminar');
                    }
                    
                    await cargarProductos(); // Recarga la lista
                    
                } catch (error) {
                    console.error('Error al eliminar:', error);
                    alert(`Error al eliminar: ${error.message}`);
                }
            }
        }

        // Clic en botón Editar
        if (e.target.classList.contains('edit')) {
            const id = e.target.dataset.id;
            try {
                const response = await fetch(`${API_URL}/${id}`);
                if (!response.ok) throw new Error('Error al buscar producto para editar');
                const producto = await response.json();

                // Llenar el formulario
                productoIdInput.value = producto.id;
                document.getElementById('nombre').value = producto.nombre;
                document.getElementById('sku').value = producto.sku;
                document.getElementById('descripcion').value = producto.descripcion;
                document.getElementById('precio').value = producto.precio;
                document.getElementById('vencimiento').value = producto.vencimiento;
                document.getElementById('categoria').value = producto.categoria;
                
                btnCancelar.style.display = 'inline-block';
                window.scrollTo(0, 0); // Sube al formulario

            } catch (error) {
                console.error('Error al cargar para editar:', error);
                alert(`Error al cargar datos para editar: ${error.message}`);
            }
        }
    });

    // --- 4. Botón Cancelar Edición ---
    btnCancelar.addEventListener('click', limpiarFormulario);

    function limpiarFormulario() {
        form.reset();
        productoIdInput.value = '';
        btnCancelar.style.display = 'none';
    }

    // --- Carga inicial de datos ---
    cargarProductos();
});

