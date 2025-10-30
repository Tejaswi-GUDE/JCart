document.addEventListener('DOMContentLoaded', () => {
    const productList = document.getElementById('product-list');
    const cartIcon = document.getElementById('cart-icon');
    const cartModal = document.getElementById('cart-modal');
    const closeButton = document.querySelector('.close-button');
    const cartItemsContainer = document.getElementById('cart-items-container');
    const cartTotalSpan = document.getElementById('cart-total');
    const cartCountSpan = document.getElementById('cart-count');

    // Fetch products from the backend and display them
    const fetchAndDisplayProducts = async () => {
        try {
            const response = await fetch('api/products');
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const products = await response.json();

            productList.innerHTML = ''; // Clear existing products
            products.forEach(product => {
                const productCard = document.createElement('div');
                productCard.className = 'product-card';
                productCard.innerHTML =
                    '<img src="' + product.imageUrl + '" alt="' + product.name + '" class="product-image">' +
                    '<div class="product-info">' +
                        '<h3>' + product.name + '</h3>' +
                        '<p>' + product.description + '</p>' +
                        '<p class="product-price">₹' + product.price.toFixed(2) + '</p>' +
                        '<button class="add-to-cart-btn" data-product-id="' + product.id + '">Add to Cart</button>' +
                    '</div>';
                productList.appendChild(productCard);
            });
        } catch (error) {
            console.error('Failed to fetch products:', error);
            productList.innerHTML = '<p>Error loading products. Please try again later.</p>';
        }
    };

    // Fetch cart items and display them in the modal
    const fetchAndDisplayCart = async () => {
        try {
            const response = await fetch('api/cart');
            if (!response.ok) throw new Error('Failed to fetch cart');
            const cartItems = await response.json();

            cartItemsContainer.innerHTML = ''; // Clear existing cart items
            let total = 0;
            let itemCount = 0;

            if (cartItems.length === 0) {
                cartItemsContainer.innerHTML = '<p>Your cart is empty.</p>';
            } else {
                cartItems.forEach(item => {
                    const cartItemElement = document.createElement('div');
                    cartItemElement.className = 'cart-item';
                    cartItemElement.innerHTML =
                        '<img src="' + item.imageUrl + '" alt="' + item.name + '" class="cart-item-image">' +
                        '<div class="cart-item-details">' +
                            '<h4>' + item.name + '</h4>' +
                            '<p class="cart-item-price">₹' + item.price.toFixed(2) + ' x ' + item.quantity + '</p>' +
                        '</div>' +
                        '<button class="cart-item-remove-btn" data-cart-item-id="' + item.id + '">&times;</button>';
                    cartItemsContainer.appendChild(cartItemElement);
                    total += item.price * item.quantity;
                    itemCount += item.quantity;
                });
            }

            cartTotalSpan.textContent = total.toFixed(2);
            cartCountSpan.textContent = itemCount;
        } catch (error) {
            console.error('Failed to display cart:', error);
        }
    };

    // Add an item to the cart
    const addToCart = async (productId) => {
        try {
            const response = await fetch('api/cart', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ productId: Number(productId) })
            });

            if (response.ok) {
                await fetchAndDisplayCart(); // Refresh cart view
            } else {
                throw new Error('Failed to add item to cart');
            }
        } catch (error) {
            console.error(error);
        }
    };

    // Remove an item from the cart
    const removeFromCart = async (cartItemId) => {
        try {
            const response = await fetch('api/cart?id=' + cartItemId, {
                method: 'DELETE'
            });

            if (response.ok) {
                await fetchAndDisplayCart(); // Refresh cart view
            } else {
                throw new Error('Failed to remove item from cart');
            }
        } catch (error) {
            console.error(error);
        }
    };

    // Listen for clicks on "Add to Cart" buttons
    productList.addEventListener('click', (event) => {
        if (event.target.classList.contains('add-to-cart-btn')) {
            const productId = event.target.getAttribute('data-product-id');
			console.log('Adding: ',{productId});
            addToCart(productId);
        }
    });

    // Listen for clicks to remove items from the cart
    cartItemsContainer.addEventListener('click', (event) => {
        if (event.target.classList.contains('cart-item-remove-btn')) {
            const cartItemId = event.target.getAttribute('data-cart-item-id');
            removeFromCart(cartItemId);
        }
    });

    // Open the cart modal when the cart icon is clicked
    cartIcon.addEventListener('click', () => {
        cartModal.style.display = 'block';
        fetchAndDisplayCart();
    });

    // Close the cart modal
    closeButton.addEventListener('click', () => {
        cartModal.style.display = 'none';
    });

    // Close modal if user clicks outside of the modal content
    window.addEventListener('click', (event) => {
        if (event.target === cartModal) {
            cartModal.style.display = 'none';
        }
    });

    // Load products and cart count on page load
    fetchAndDisplayProducts();
    fetchAndDisplayCart();
});
