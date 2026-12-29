import React from 'react';
import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <div className="brand" style={{ color: '#fff', marginBottom: 14 }}>
              <span className="brand-mark" style={{ background: '#b89352', color: '#1b3b2f' }}>N</span>
              <span>NovaCart</span>
            </div>
            <p style={{ color: 'rgba(247,244,238,0.75)', maxWidth: 340, fontSize: 14 }}>
              Thoughtfully curated home essentials, everyday tech, heirloom apparel, and botanical rituals. Built as the Wipro TalentNext Java Full Stack Phase 2 Capstone by Vamsi Merla.
            </p>
          </div>
          <div>
            <h4>Shop</h4>
            <ul>
              <li><Link to="/shop">All Products</Link></li>
              <li><Link to="/shop?category=home-living">Home &amp; Living</Link></li>
              <li><Link to="/shop?category=everyday-tech">Everyday Tech</Link></li>
              <li><Link to="/shop?category=kitchen-dining">Kitchen &amp; Dining</Link></li>
              <li><Link to="/shop?category=wellness-beauty">Wellness &amp; Beauty</Link></li>
            </ul>
          </div>
          <div>
            <h4>Account</h4>
            <ul>
              <li><Link to="/profile">My Profile</Link></li>
              <li><Link to="/orders">Order History</Link></li>
              <li><Link to="/wishlist">Saved Wishlist</Link></li>
              <li><Link to="/cart">Shopping Bag</Link></li>
            </ul>
          </div>
          <div>
            <h4>Architecture</h4>
            <ul>
              <li>React + Vite Frontend</li>
              <li>11 Spring Boot Microservices</li>
              <li>MySQL · Eureka · API Gateway</li>
              <li>Kafka · Resilience4j · JWT</li>
              <li>Simulated Academic Checkout</li>
            </ul>
          </div>
        </div>
        <div className="footer-bottom">
          <span>© 2026 NovaCart · Vamsi Merla · Wipro TalentNext Phase 2 Capstone</span>
          <span>Academic Demonstration — Simulated Payments Only</span>
        </div>
      </div>
    </footer>
  );
}
