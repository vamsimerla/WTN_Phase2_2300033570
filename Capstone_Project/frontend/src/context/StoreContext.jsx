import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { cartApi, userApi } from '../api/client';
import { useAuth } from './AuthContext';

const StoreContext = createContext(null);

export function StoreProvider({ children }) {
  const { user } = useAuth();
  const [cart, setCart] = useState({ items: [], subtotal: 0, totalQuantity: 0 });
  const [wishlistIds, setWishlistIds] = useState([]);
  const [toasts, setToasts] = useState([]);

  const notify = useCallback((message, type = 'info') => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, message, type }]);
    setTimeout(() => setToasts((prev) => prev.filter((t) => t.id !== id)), 3200);
  }, []);

  const refreshCart = useCallback(async () => {
    if (!user?.id) {
      setCart({ items: [], subtotal: 0, totalQuantity: 0 });
      return;
    }
    try {
      const data = await cartApi.getCart(user.id);
      const items = data.items || [];
      const subtotal = items.reduce((s, i) => s + Number(i.unitPrice) * i.quantity, 0);
      const totalQuantity = items.reduce((s, i) => s + i.quantity, 0);
      setCart({ ...data, items, subtotal, totalQuantity });
    } catch {
      // Backend may be offline during initial load
    }
  }, [user?.id]);

  const refreshWishlist = useCallback(async () => {
    if (!user?.id) {
      setWishlistIds([]);
      return;
    }
    try {
      const rows = await userApi.getWishlist(user.id);
      setWishlistIds(rows.map((r) => r.productId));
    } catch {
      setWishlistIds([]);
    }
  }, [user?.id]);

  useEffect(() => {
    refreshCart();
    refreshWishlist();
  }, [refreshCart, refreshWishlist]);

  const addToCart = async (product, quantity = 1) => {
    if (!user?.id) {
      notify('Please sign in to add items to your bag.', 'error');
      return false;
    }
    try {
      await cartApi.addItem(user.id, {
        productId: product.id,
        productName: product.name,
        productSku: product.sku,
        imageUrl: product.imageUrl,
        unitPrice: Number(product.price),
        quantity,
      });
      await refreshCart();
      notify(`Added "${product.name}" to your bag.`);
      return true;
    } catch (err) {
      notify(err.message, 'error');
      return false;
    }
  };

  const updateCartQty = async (productId, quantity) => {
    if (!user?.id) return;
    try {
      await cartApi.updateQty(user.id, productId, quantity);
      await refreshCart();
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const removeFromCart = async (productId) => {
    if (!user?.id) return;
    try {
      await cartApi.removeItem(user.id, productId);
      await refreshCart();
      notify('Item removed from your bag.');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const toggleWishlist = async (product) => {
    if (!user?.id) {
      notify('Please sign in to save items to your wishlist.', 'error');
      return false;
    }
    const exists = wishlistIds.includes(product.id);
    try {
      if (exists) {
        await userApi.removeWishlist(user.id, product.id);
        setWishlistIds((prev) => prev.filter((id) => id !== product.id));
        notify('Removed from wishlist.');
      } else {
        await userApi.addWishlist(user.id, product.id);
        setWishlistIds((prev) => [...prev, product.id]);
        notify(`Saved "${product.name}" to wishlist.`);
      }
      return true;
    } catch (err) {
      notify(err.message, 'error');
      return false;
    }
  };

  return (
    <StoreContext.Provider
      value={{
        cart,
        wishlistIds,
        refreshCart,
        refreshWishlist,
        addToCart,
        updateCartQty,
        removeFromCart,
        toggleWishlist,
        notify,
      }}
    >
      {children}
      <div className="toast-container" aria-live="polite">
        {toasts.map((t) => (
          <div key={t.id} className={`toast ${t.type === 'error' ? 'error' : ''}`}>
            {t.message}
          </div>
        ))}
      </div>
    </StoreContext.Provider>
  );
}

export const useStore = () => useContext(StoreContext);
