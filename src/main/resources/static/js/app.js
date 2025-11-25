const API_BASE_URL = '/api/products';

// State management
let currentView = 'products';
let currentProducts = [];
let editingProductId = null;

// DOM Elements
const productsView = document.getElementById('productsView');
const addProductView = document.getElementById('addProductView');
const updateProductView = document.getElementById('updateProductView');
const productsGrid = document.getElementById('productsGrid');
const categoryFilter = document.getElementById('categoryFilter');
const productModal = document.getElementById('productModal');
const addProductForm = document.getElementById('addProductForm');
const updateProductForm = document.getElementById('updateProductForm');
const updateFormTitle = document.getElementById('updateFormTitle');
const viewProductsBtn = document.getElementById('viewProductsBtn');
const addProductBtn = document.getElementById('addProductBtn');
const refreshBtn = document.getElementById('refreshBtn');
const addCancelBtn = document.getElementById('addCancelBtn');
const updateCancelBtn = document.getElementById('updateCancelBtn');
const closeModal = document.querySelector('.close');

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    loadCategories();
    loadProducts();
    setupEventListeners();
});

// Event Listeners
function setupEventListeners() {
    viewProductsBtn.addEventListener('click', () => switchView('products'));
    addProductBtn.addEventListener('click', () => switchView('add'));
    categoryFilter.addEventListener('change', handleCategoryFilter);
    refreshBtn.addEventListener('click', () => {
        // Reset category filter and reload all products (including custom ones)
        loadProducts();
    });
    addProductForm.addEventListener('submit', handleAddFormSubmit);
    updateProductForm.addEventListener('submit', handleUpdateFormSubmit);
    addCancelBtn.addEventListener('click', () => switchView('products'));
    updateCancelBtn.addEventListener('click', () => switchView('products'));
    closeModal.addEventListener('click', () => closeProductModal());
    
    window.addEventListener('click', (e) => {
        if (e.target === productModal) {
            closeProductModal();
        }
    });
}

// View Management
function switchView(view) {
    currentView = view;
    
    if (view === 'products') {
        productsView.classList.add('active');
        addProductView.classList.remove('active');
        updateProductView.classList.remove('active');
        viewProductsBtn.classList.add('active');
        addProductBtn.classList.remove('active');
        resetAddForm();
        resetUpdateForm();
    } else if (view === 'add') {
        productsView.classList.remove('active');
        addProductView.classList.add('active');
        updateProductView.classList.remove('active');
        viewProductsBtn.classList.remove('active');
        addProductBtn.classList.add('active');
        resetAddForm();
    } else if (view === 'update') {
        productsView.classList.remove('active');
        addProductView.classList.remove('active');
        updateProductView.classList.add('active');
        viewProductsBtn.classList.remove('active');
        addProductBtn.classList.remove('active');
    }
}

// API Calls
async function loadProducts() {
    try {
        showLoading();
        // Reset category filter to show all products
        categoryFilter.value = '';
        
        const response = await fetch(API_BASE_URL);
        if (!response.ok) throw new Error('Failed to load products');
        
        const products = await response.json();
        currentProducts = products;
        displayProducts(products);
    } catch (error) {
        showError('Failed to load products: ' + error.message);
    }
}

async function loadProductById(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/${id}`);
        if (!response.ok) throw new Error('Failed to load product');
        return await response.json();
    } catch (error) {
        showError('Failed to load product: ' + error.message);
        return null;
    }
}

async function loadCategories() {
    try {
        const response = await fetch(`${API_BASE_URL}/categories`);
        if (!response.ok) throw new Error('Failed to load categories');
        
        const categories = await response.json();
        populateCategoryFilter(categories);
    } catch (error) {
        console.error('Failed to load categories:', error);
    }
}

async function createProduct(productData) {
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(productData),
        });
        
        if (!response.ok) throw new Error('Failed to create product');
        return await response.json();
    } catch (error) {
        throw new Error('Failed to create product: ' + error.message);
    }
}

async function updateProduct(id, productData) {
    try {
        const response = await fetch(`${API_BASE_URL}/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(productData),
        });
        
        if (!response.ok) throw new Error('Failed to update product');
        return await response.json();
    } catch (error) {
        throw new Error('Failed to update product: ' + error.message);
    }
}

async function deleteProduct(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/${id}`, {
            method: 'DELETE',
        });
        
        if (!response.ok) throw new Error('Failed to delete product');
        return true;
    } catch (error) {
        throw new Error('Failed to delete product: ' + error.message);
    }
}

// Helper function to get image URL (with fallback)
function getImageUrl(imageUrl) {
    if (!imageUrl || imageUrl.trim() === '') {
        // Return a placeholder image when no image is provided
        return 'https://via.placeholder.com/400/cccccc/666666?text=No+Image';
    }
    
    // If it's already a full URL (from FakeStore API), use it as-is
    if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
        return imageUrl;
    }
    
    // If it's a local upload path, use it directly
    if (imageUrl.startsWith('/uploads/')) {
        return imageUrl;
    }
    
    // Default fallback
    return imageUrl;
}

// Display Functions
function displayProducts(products) {
    if (products.length === 0) {
        productsGrid.innerHTML = '<div class="empty-state"><h3>No products found</h3><p>Try selecting a different category.</p></div>';
        return;
    }

    productsGrid.innerHTML = products.map(product => {
        // Check if it's a custom product (ID >= 10000) or a customized FakeStore product
        const isCustomProduct = product.id >= 10000;
        const isCustomizedFakeStore = product.id < 10000; // FakeStore products that might be customized
        // Note: We can't easily detect if it's customized from the frontend,
        // but the backend will show the customized version if it exists
        const customBadge = isCustomProduct ? '<span class="custom-badge">Your Product</span>' : '';
        const imageUrl = getImageUrl(product.image);
        
        return `
        <div class="product-card ${isCustomProduct ? 'custom-product' : ''}">
            <img src="${imageUrl}" 
                 alt="${product.title}" 
                 class="product-image"
                 loading="lazy"
                 onerror="this.src='https://via.placeholder.com/300?text=Image+Not+Available'">
            <div class="product-info">
                ${customBadge}
                <h3 class="product-title">${product.title}</h3>
                <span class="product-category">${product.category || 'Uncategorized'}</span>
                <div class="product-price">$${product.price?.toFixed(2) || '0.00'}</div>
                <div class="product-actions">
                    <button class="btn btn-primary" onclick="viewProductDetails(${product.id})">
                        View Details
                    </button>
                    <button class="btn btn-edit" onclick="editProduct(${product.id})">
                        Edit
                    </button>
                    <button class="btn btn-danger" onclick="confirmDelete(${product.id})">
                        Delete
                    </button>
                </div>
            </div>
        </div>
    `;
    }).join('');
}

function populateCategoryFilter(categories) {
    categoryFilter.innerHTML = '<option value="">All Categories</option>' +
        categories.map(cat => 
            `<option value="${cat}">${cat.charAt(0).toUpperCase() + cat.slice(1)}</option>`
        ).join('');
}

async function viewProductDetails(id) {
    const product = await loadProductById(id);
    if (!product) return;

    const isCustomProduct = product.id >= 10000;
    const customBadge = isCustomProduct ? '<span class="custom-badge">Your Product</span>' : '';
    const rating = product.rating ? 
        `<p><strong>Rating:</strong> ${product.rating.rate} (${product.rating.count} reviews)</p>` : '';
    const imageUrl = getImageUrl(product.image);

    document.getElementById('productDetails').innerHTML = `
        <img src="${imageUrl}" 
             alt="${product.title}" 
             class="product-detail-image"
             onerror="this.src='https://via.placeholder.com/400?text=Image+Not+Available'">
        ${customBadge}
        <h2 class="product-detail-title">${product.title}</h2>
        <span class="product-detail-category">${product.category || 'Uncategorized'}</span>
        <div class="product-detail-price">$${product.price?.toFixed(2) || '0.00'}</div>
        <p class="product-detail-description">${product.description || 'No description available.'}</p>
        ${rating}
        <div class="product-actions">
            <button class="btn btn-edit" onclick="editProduct(${product.id}); closeProductModal();">
                Edit Product
            </button>
            <button class="btn btn-danger" onclick="confirmDelete(${product.id}); closeProductModal();">
                Delete Product
            </button>
        </div>
    `;
    
    productModal.classList.add('active');
}

function closeProductModal() {
    productModal.classList.remove('active');
}

// Form Handling
async function editProduct(id) {
    // Load the product (will be merged with partial updates if it's a FakeStore product)
    const product = await loadProductById(id);
    if (!product) {
        showError('Product not found');
        return;
    }

    editingProductId = id;
    const isFakeStoreProduct = id < 10000;
    
    // Store original product data for comparison (needed for FakeStore products)
    window.originalProductData = {
        id: product.id,
        title: product.title,
        price: product.price,
        description: product.description,
        category: product.category,
        image: product.image
    };
    
    // Populate UPDATE form with current product data (merged data for FakeStore products)
    document.getElementById('updateProductId').value = product.id;
    document.getElementById('updateTitle').value = product.title || '';
    document.getElementById('updatePrice').value = product.price || '';
    document.getElementById('updateDescription').value = product.description || '';
    document.getElementById('updateCategory').value = product.category || '';
    
    // Set existing image path
    const imagePath = product.image || '';
    document.getElementById('updateImage').value = imagePath;
    
    // Show existing image preview if it exists
    if (imagePath) {
        const previewDiv = document.getElementById('updateImagePreview');
        const previewImg = document.getElementById('updatePreviewImg');
        previewImg.src = getImageUrl(imagePath);
        previewDiv.style.display = 'block';
    } else {
        clearUpdateImagePreview();
    }

    // Update form title based on product type
    if (isFakeStoreProduct) {
        updateFormTitle.textContent = 'Update FakeStore Product (Only changed fields will be saved)';
    } else {
        updateFormTitle.textContent = 'Update Product';
    }
    
    // Switch to UPDATE view (not add view)
    switchView('update');
}

// Handle Add Product Form Submit
async function handleAddFormSubmit(e) {
    e.preventDefault();

    const fileInput = document.getElementById('imageFile');
    const file = fileInput.files[0];
    
    let imagePath = '';

    // Upload new image if a file is selected
    if (file) {
        try {
            const formData = new FormData();
            formData.append('file', file);
            
            const uploadResponse = await fetch('/api/upload/image', {
                method: 'POST',
                body: formData
            });
            
            const uploadResult = await uploadResponse.json();
            
            if (uploadResult.success) {
                imagePath = uploadResult.filePath;
            } else {
                throw new Error(uploadResult.message || 'Failed to upload image');
            }
        } catch (error) {
            showError('Failed to upload image: ' + error.message);
            return;
        }
    }

    // Image is optional - use empty string if no image provided
    const productData = {
        title: document.getElementById('title').value,
        price: parseFloat(document.getElementById('price').value),
        description: document.getElementById('description').value,
        category: document.getElementById('category').value,
        image: imagePath || '', // Empty string if no image
    };

    try {
        await createProduct(productData);
        showSuccess('Product created successfully! It will now appear in your shop.');
        
        resetAddForm();
        switchView('products');
        // Small delay to ensure the product is stored before reloading
        setTimeout(() => {
            categoryFilter.value = '';
            loadProducts();
        }, 300);
    } catch (error) {
        showError(error.message);
    }
}

// Handle Update Product Form Submit
async function handleUpdateFormSubmit(e) {
    e.preventDefault();

    const productId = parseInt(document.getElementById('updateProductId').value);
    if (!productId) {
        showError('Product ID is missing');
        return;
    }

    const fileInput = document.getElementById('updateImageFile');
    const file = fileInput.files[0];
    
    let imagePath = document.getElementById('updateImage').value; // Existing image path

    // Upload new image if a file is selected
    if (file) {
        try {
            const formData = new FormData();
            formData.append('file', file);
            
            const uploadResponse = await fetch('/api/upload/image', {
                method: 'POST',
                body: formData
            });
            
            const uploadResult = await uploadResponse.json();
            
            if (uploadResult.success) {
                imagePath = uploadResult.filePath;
            } else {
                throw new Error(uploadResult.message || 'Failed to upload image');
            }
        } catch (error) {
            showError('Failed to upload image: ' + error.message);
            return;
        }
    }

    const productData = {
        title: document.getElementById('updateTitle').value,
        price: parseFloat(document.getElementById('updatePrice').value),
        description: document.getElementById('updateDescription').value,
        category: document.getElementById('updateCategory').value,
        image: imagePath || '',
    };

    try {
        await updateProduct(productId, productData);
        const isFakeStoreProduct = productId < 10000;
        const message = isFakeStoreProduct 
            ? 'Product updated successfully! Only changed fields have been saved.'
            : 'Product updated successfully!';
        showSuccess(message);
        
        resetUpdateForm();
        switchView('products');
        setTimeout(() => {
            categoryFilter.value = '';
            loadProducts();
        }, 300);
    } catch (error) {
        showError(error.message);
    }
}

function resetAddForm() {
    addProductForm.reset();
    document.getElementById('image').value = '';
    clearImagePreview();
}

function resetUpdateForm() {
    updateProductForm.reset();
    document.getElementById('updateProductId').value = '';
    document.getElementById('updateImage').value = '';
    clearUpdateImagePreview();
    editingProductId = null;
    window.originalProductData = null; // Clear original product data
    updateFormTitle.textContent = 'Update Product';
}

// Category Filter
async function handleCategoryFilter() {
    const selectedCategory = categoryFilter.value;
    
    if (!selectedCategory) {
        // Show all products (including custom ones)
        await loadProducts();
        return;
    }

    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/category/${selectedCategory}`);
        if (!response.ok) throw new Error('Failed to filter products');
        
        const products = await response.json();
        // Update currentProducts to include filtered results
        currentProducts = products;
        displayProducts(products);
    } catch (error) {
        showError('Failed to filter products: ' + error.message);
    }
}

// Delete Confirmation
async function confirmDelete(id) {
    const message = 'Are you sure you want to delete this product? It will be hidden from the product list.';
    
    if (!confirm(message)) {
        return;
    }

    try {
        await deleteProduct(id);
        showSuccess('Product deleted successfully! It has been hidden from the product list.');
        loadProducts();
    } catch (error) {
        showError(error.message);
    }
}

// UI Helpers
function showLoading() {
    productsGrid.innerHTML = '<div class="loading">Loading products...</div>';
}

function showError(message) {
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error';
    errorDiv.textContent = message;
    productsGrid.insertBefore(errorDiv, productsGrid.firstChild);
    
    setTimeout(() => {
        errorDiv.remove();
    }, 5000);
}

function showSuccess(message) {
    // Create a temporary success notification
    const successDiv = document.createElement('div');
    successDiv.className = 'success-notification';
    successDiv.textContent = message;
    successDiv.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: var(--secondary-color);
        color: white;
        padding: 1rem 1.5rem;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.2);
        z-index: 10000;
        animation: slideIn 0.3s ease;
    `;
    document.body.appendChild(successDiv);
    
    setTimeout(() => {
        successDiv.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => successDiv.remove(), 300);
    }, 3000);
}


// Handle file selection
function handleFileSelect(input) {
    const file = input.files[0];
    if (!file) {
        clearImagePreview();
        return;
    }

    // Validate file type
    const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'];
    if (!allowedTypes.includes(file.type)) {
        alert('Invalid file type. Please select a JPG, PNG, GIF, or WEBP image.');
        input.value = '';
        clearImagePreview();
        return;
    }

    // Validate file size (5MB)
    if (file.size > 5 * 1024 * 1024) {
        alert('File size exceeds 5MB limit. Please select a smaller image.');
        input.value = '';
        clearImagePreview();
        return;
    }

    // Show preview
    const previewDiv = document.getElementById('imagePreview');
    const previewImg = document.getElementById('previewImg');
    
    const reader = new FileReader();
    reader.onload = function(e) {
        previewImg.src = e.target.result;
        previewDiv.style.display = 'block';
    };
    reader.readAsDataURL(file);
}

// Clear image preview
function clearImagePreview() {
    const previewDiv = document.getElementById('imagePreview');
    const fileInput = document.getElementById('imageFile');
    const hiddenInput = document.getElementById('image');
    
    previewDiv.style.display = 'none';
    fileInput.value = '';
    hiddenInput.value = '';
}

// Handle file selection for update form
function handleUpdateFileSelect(input) {
    const file = input.files[0];
    if (!file) {
        clearUpdateImagePreview();
        return;
    }

    // Validate file type
    const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'];
    if (!allowedTypes.includes(file.type)) {
        alert('Invalid file type. Please select a JPG, PNG, GIF, or WEBP image.');
        input.value = '';
        clearUpdateImagePreview();
        return;
    }

    // Validate file size (5MB)
    if (file.size > 5 * 1024 * 1024) {
        alert('File size exceeds 5MB limit. Please select a smaller image.');
        input.value = '';
        clearUpdateImagePreview();
        return;
    }

    // Show preview
    const previewDiv = document.getElementById('updateImagePreview');
    const previewImg = document.getElementById('updatePreviewImg');
    
    const reader = new FileReader();
    reader.onload = function(e) {
        previewImg.src = e.target.result;
        previewDiv.style.display = 'block';
    };
    reader.readAsDataURL(file);
}

// Clear image preview for update form
function clearUpdateImagePreview() {
    const previewDiv = document.getElementById('updateImagePreview');
    const fileInput = document.getElementById('updateImageFile');
    const hiddenInput = document.getElementById('updateImage');
    
    previewDiv.style.display = 'none';
    fileInput.value = '';
    // Don't clear hiddenInput.value - keep existing image path if updating
}

// Make functions available globally for onclick handlers
window.viewProductDetails = viewProductDetails;
window.editProduct = editProduct;
window.confirmDelete = confirmDelete;
window.closeProductModal = closeProductModal;
window.handleFileSelect = handleFileSelect;
window.clearImagePreview = clearImagePreview;
window.handleUpdateFileSelect = handleUpdateFileSelect;
window.clearUpdateImagePreview = clearUpdateImagePreview;

