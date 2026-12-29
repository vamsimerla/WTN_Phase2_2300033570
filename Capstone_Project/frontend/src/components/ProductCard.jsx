import React from 'react';
import { Link } from 'react-router-dom';
import { Heart, ShoppingBag, Star } from 'lucide-react';
import { useStore } from '../context/StoreContext';
import { formatCurrency, resolveImage } from '../utils/format';

export default function ProductCard({ product, index = 0 }) {
  const { wishlistIds, toggleWishlist, addToCart } = useStore();
  const wished = wishlistIds.includes(product.id);
  const outOfStock = (product.stockQuantity ?? 0) <= 0;
  const hasDiscount = product.compareAtPrice && Number(product.compareAtPrice) > Number(product.price);

  return (
    <article className="product-card">
      <div className="product-media">
        <Link to={`/products/${product.id}`} aria-label={`View ${product.name}`}>
          <img
            src={resolveImage(product.imageUrl, index)}
            alt={product.name}
            loading="lazy"
          />
        </Link>
        {outOfStock ? (
          <span className="product-tag" style={{ background: '#7c2f25' }}>Sold Out</span>
        ) : hasDiscount ? (
          <span className="product-tag sale">Curated Offer</span>
        ) : product.featured ? (
          <span className="product-tag">Featured</span>
        ) : null}
        <button
          type="button"
          className={`product-wish ${wished ? 'active' : ''}`}
          aria-label={wished ? `Remove ${product.name} from wishlist` : `Save ${product.name} to wishlist`}
          onClick={() => toggleWishlist(product)}
        >
          <Heart size={15} fill={wished ? 'currentColor' : 'none'} />
        </button>
        {!outOfStock && (
          <div className="product-quick">
            <button
              type="button"
              className="btn btn-primary btn-sm btn-block"
              onClick={() => addToCart(product, 1)}
            >
              <ShoppingBag size={14} /> Add to Bag
            </button>
          </div>
        )}
      </div>

      <div className="product-body">
        <span className="product-brand">{product.brand || product.category?.name || 'NovaCart'}</span>
        <Link to={`/products/${product.id}`} className="product-title">
          {product.name}
        </Link>
        <div className="product-rating">
          <Star size={13} fill="#b89352" stroke="#b89352" />
          <span>{Number(product.ratingAvg || 4.8).toFixed(1)}</span>
          <span style={{ color: 'var(--ink-subtle)' }}>({product.reviewCount || 0})</span>
        </div>
        <div className="product-price-row">
          <span className="price">{formatCurrency(product.price)}</span>
          {hasDiscount && (
            <span className="price-compare">{formatCurrency(product.compareAtPrice)}</span>
          )}
        </div>
      </div>
    </article>
  );
}
