import React, { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Heart, ShoppingBag, User, Menu, X, ShieldCheck, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useStore } from '../context/StoreContext';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { cart, wishlistIds } = useStore();
  const [menuOpen, setMenuOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    setMenuOpen(false);
    navigate('/');
  };

  return (
    <>
      <div className="announcement">
        Complimentary express shipping on orders above <span>₹5,000</span> · Academic Demo Mode (Simulated Payments Only)
      </div>
      <header className="navbar">
        <div className="container navbar-inner">
          <Link to="/" className="brand" onClick={() => setMenuOpen(false)}>
            <span className="brand-mark">N</span>
            <span>NovaCart</span>
          </Link>

          <nav className={`nav-links ${menuOpen ? 'open' : ''}`} aria-label="Primary navigation">
            <NavLink to="/" end className="nav-link" onClick={() => setMenuOpen(false)}>Home</NavLink>
            <NavLink to="/shop" className="nav-link" onClick={() => setMenuOpen(false)}>Shop</NavLink>
            <NavLink to="/orders" className="nav-link" onClick={() => setMenuOpen(false)}>Orders</NavLink>
            {isAdmin && (
              <NavLink to="/admin" className="nav-link" onClick={() => setMenuOpen(false)}>
                Admin
              </NavLink>
            )}
            {menuOpen && user && (
              <button type="button" className="btn btn-outline btn-sm" onClick={handleLogout}>
                Sign out
              </button>
            )}
          </nav>

          <div className="nav-actions">
            {isAdmin && (
              <Link to="/admin" className="icon-btn" aria-label="Admin dashboard" title="Admin Dashboard">
                <ShieldCheck size={19} />
              </Link>
            )}
            <Link to="/wishlist" className="icon-btn" aria-label={`Wishlist (${wishlistIds.length} items)`}>
              <Heart size={19} />
              {wishlistIds.length > 0 && <span className="badge-dot">{wishlistIds.length}</span>}
            </Link>
            <Link to="/cart" className="icon-btn" aria-label={`Shopping bag (${cart.totalQuantity} items)`}>
              <ShoppingBag size={19} />
              {cart.totalQuantity > 0 && <span className="badge-dot">{cart.totalQuantity}</span>}
            </Link>
            {user ? (
              <>
                <Link to="/profile" className="icon-btn" aria-label="Customer profile" title={user.fullName}>
                  <User size={19} />
                </Link>
                <button
                  type="button"
                  className="icon-btn"
                  aria-label="Sign out"
                  title="Sign out"
                  onClick={handleLogout}
                >
                  <LogOut size={18} />
                </button>
              </>
            ) : (
              <Link to="/login" className="btn btn-primary btn-sm">Sign in</Link>
            )}
            <button
              type="button"
              className="icon-btn mobile-toggle"
              aria-label="Toggle navigation menu"
              onClick={() => setMenuOpen((o) => !o)}
            >
              {menuOpen ? <X size={20} /> : <Menu size={20} />}
            </button>
          </div>
        </div>
      </header>
    </>
  );
}
