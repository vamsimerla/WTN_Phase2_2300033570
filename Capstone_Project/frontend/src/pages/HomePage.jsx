import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, ShieldCheck, Truck, Sparkles, RefreshCw } from 'lucide-react';
import { catalogApi } from '../api/client';
import ProductCard from '../components/ProductCard';
import { resolveImage } from '../utils/format';

export default function HomePage() {
  const [featured, setFeatured] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([catalogApi.featured(), catalogApi.listCategories()])
      .then(([prodData, catData]) => {
        setFeatured(prodData.slice(0, 8));
        setCategories(catData.slice(0, 4));
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <>
      <section className="hero">
        <img
          src="/images/hero-living.jpg"
          alt="Sunlit minimalist living room with forest green armchair and ceramic pour-over coffee set"
          className="hero-bg"
        />
        <div className="hero-overlay" />
        <div className="container">
          <div className="hero-content">
            <span className="eyebrow">Autumn · Winter Collection 2026</span>
            <h1 className="hero-title">
              Elevated objects for <em>calm</em> everyday living
            </h1>
            <p className="hero-copy">
              Discover tactile ceramics, brushed brass lighting, refined everyday tech, and botanical home rituals curated for lasting beauty.
            </p>
            <div className="hero-actions">
              <Link to="/shop" className="btn btn-primary btn-lg">
                Explore Collection <ArrowRight size={16} />
              </Link>
              <Link to="/shop?category=home-living" className="btn btn-outline btn-lg">
                Home &amp; Living
              </Link>
            </div>
            <div className="hero-meta">
              <div className="hero-stat">
                <strong>20+</strong>
                <span>Curated Essentials</span>
              </div>
              <div className="hero-stat">
                <strong>11</strong>
                <span>Microservices</span>
              </div>
              <div className="hero-stat">
                <strong>4.8★</strong>
                <span>Customer Rating</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <div className="value-strip">
        <div className="container grid grid-4">
          <div className="value-item">
            <div className="value-icon"><Truck size={19} /></div>
            <div><strong>Express Delivery</strong><span>Free above ₹5,000 across India</span></div>
          </div>
          <div className="value-item">
            <div className="value-icon"><ShieldCheck size={19} /></div>
            <div><strong>JWT &amp; Security</strong><span>Spring Security role-based auth</span></div>
          </div>
          <div className="value-item">
            <div className="value-icon"><Sparkles size={19} /></div>
            <div><strong>Curated Quality</strong><span>Small-batch materials &amp; finish</span></div>
          </div>
          <div className="value-item">
            <div className="value-icon"><RefreshCw size={19} /></div>
            <div><strong>Live Tracking</strong><span>Event-driven order updates</span></div>
          </div>
        </div>
      </div>

      <section className="section">
        <div className="container">
          <div className="section-header">
            <div>
              <span className="eyebrow">Shop By Discipline</span>
              <h2 className="section-title">Category Collections</h2>
            </div>
            <Link to="/shop" className="btn btn-outline btn-sm">View All Categories</Link>
          </div>

          {error && (
            <div className="alert alert-info">
              Backend services appear offline ({error}). Start the Spring Boot services and MySQL database to load live catalog data.
            </div>
          )}

          {loading ? (
            <div className="grid grid-4">
              {[0, 1, 2, 3].map((i) => <div key={i} className="skeleton" style={{ height: 320 }} />)}
            </div>
          ) : (
            <div className="grid grid-4">
              {categories.map((cat, idx) => (
                <Link key={cat.id} to={`/shop?category=${cat.slug}`} className="cat-card">
                  <img src={resolveImage(cat.imageUrl, idx)} alt={cat.name} />
                  <div className="cat-card-body">
                    <h3>{cat.name}</h3>
                    <span>Browse Collection →</span>
                  </div>
                </Link>
              ))}
            </div>
          )}
        </div>
      </section>

      <section className="section section-tight">
        <div className="container">
          <div className="section-header">
            <div>
              <span className="eyebrow">Editors’ Selection</span>
              <h2 className="section-title">Featured Pieces</h2>
              <p className="section-subtitle">
                Signature favorites blending timeless proportion, natural textures, and effortless utility.
              </p>
            </div>
            <Link to="/shop" className="btn btn-primary btn-sm">Shop Full Catalog</Link>
          </div>

          {loading ? (
            <div className="grid grid-4">
              {[0, 1, 2, 3].map((i) => <div key={i} className="skeleton" style={{ height: 360 }} />)}
            </div>
          ) : featured.length > 0 ? (
            <div className="grid grid-4">
              {featured.map((prod, idx) => (
                <ProductCard key={prod.id} product={prod} index={idx} />
              ))}
            </div>
          ) : (
            <div className="empty-state">
              <h3>Catalog Ready to Connect</h3>
              <p>Run the MySQL seed script and start ProductService (port 8083) + API Gateway (port 8080) to see all 20 curated NovaCart products here.</p>
              <Link to="/shop" className="btn btn-outline">Open Shop Page</Link>
            </div>
          )}
        </div>
      </section>

      <section className="section">
        <div className="container">
          <div className="editorial-band">
            <img src="/images/editorial-craft.jpg" alt="Artisan linen, forest green ceramic bowl, brass scissors and dried eucalyptus" />
            <div className="editorial-band-copy">
              <span className="eyebrow" style={{ color: 'var(--gold-light)' }}>Our Design Philosophy</span>
              <h2>Fewer objects, crafted with intention.</h2>
              <p>
                Every piece in the NovaCart catalog is chosen for honest materials — European flax linen, brushed solid brass, Japanese forged steel, and high-fired stoneware — paired with a resilient microservices architecture built for modern scale.
              </p>
              <div style={{ marginTop: 8 }}>
                <Link to="/shop" className="btn btn-gold">Discover the Catalog</Link>
              </div>
            </div>
          </div>
        </div>
      </section>
    </>
  );
}
