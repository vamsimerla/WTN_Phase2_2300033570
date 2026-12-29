import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Heart } from 'lucide-react';
import { catalogApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';
import ProductCard from '../components/ProductCard';

export default function WishlistPage() {
  const { user } = useAuth();
  const { wishlistIds } = useStore();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!user || wishlistIds.length === 0) {
      setProducts([]);
      return;
    }
    setLoading(true);
    catalogApi.batch(wishlistIds).then(setProducts).catch(() => setProducts([])).finally(() => setLoading(false));
  }, [user, wishlistIds]);

  if (!user) {
    return (
      <div className="container section">
        <div className="empty-state">
          <Heart size={36} color="#1b3b2f" style={{ margin: '0 auto' }} />
          <h3>Sign in to access your wishlist</h3>
          <p>Save your favorite NovaCart designs and revisit them anytime.</p>
          <Link to="/login" className="btn btn-primary">Sign In</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container section-tight">
      <div className="section-header" style={{ marginBottom: 24 }}>
        <div>
          <span className="eyebrow">Curated Favorites</span>
          <h1 className="section-title">Saved Wishlist ({products.length})</h1>
        </div>
      </div>

      {loading ? (
        <div className="grid grid-4">{[0, 1, 2, 3].map((i) => <div key={i} className="skeleton" style={{ height: 340 }} />)}</div>
      ) : products.length === 0 ? (
        <div className="empty-state">
          <Heart size={36} color="#1b3b2f" style={{ margin: '0 auto' }} />
          <h3>No saved pieces yet</h3>
          <p>Tap the heart icon on any item in our catalog to keep track of pieces you love.</p>
          <Link to="/shop" className="btn btn-primary">Browse Collection</Link>
        </div>
      ) : (
        <div className="grid grid-4">
          {products.map((p, idx) => <ProductCard key={p.id} product={p} index={idx} />)}
        </div>
      )}
    </div>
  );
}
