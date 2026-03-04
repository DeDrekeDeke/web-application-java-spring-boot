import React from 'react';
import './promobutton.css'; // Ensure this matches the exact file name and case

const PromoButton = ({ text, onClick, link }) => {
    return link ? (
        <a href={link} className="promo-button-container">
            <button className="promo-button">{text}</button>
        </a>
    ) : (
        <button className="promo-button" onClick={onClick}>
            {text}
        </button>
    );
};

export default PromoButton;

