import './Shop.css';
import "bootstrap/dist/css/bootstrap.css";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import Basketball from '../images/basketball_players/pack/Tal Tech Basketball card pack pilt 1.png';
import Christmas from '../images/christmas/pack/Taltech Christmas pack.png';
import Taltech from '../images/taltech/pack/Tal Tech card pack.png';
import Teachers from '../images/teachers/pack/TalTech Teachers Pack pilt.png';
import { useCollection } from './CollectionContext';
import { useAuth } from '../contexts/authProvider';

const Shop = () => {

    const {user} = useAuth()
    const navigate = useNavigate();
    const [message, setMessage] = useState("");
    const {collection, setCollection} = useCollection("")

    const handleBuy = (price, PackName) => {
        if (user.balance >= price) {
            setCollection(PackName)
            navigate("/packshowcase");
        } else {
            setMessage("You don't have enough KarBux!");
        }
    };

    return (
        <div className="shop-container">
            <div className="shop-header">
                <h1 className="shop-title">
                    <span className="shop-text-green">BUY</span>{" "}
                    <span className="shop-text-yellow">PACKS</span>
                </h1>
            </div>
            <div className="packs-container">
                {/*Pack 1*/}
                <div className="pack-card">
                    <img src={Basketball} className="pack-image" />
                    <p className="pack-price">4.00 KarBux</p>
                    <button className="buy-button" onClick={() => handleBuy(400, "Basketball")}>BUY</button>
                </div>

                {/*Pack 2*/}
                <div className="pack-card">
                    <img src={Christmas} className="pack-image" />
                    <p className="pack-price">4.00 KarBux</p>
                    <button className="buy-button" onClick={() => handleBuy(400, "Christmas")}>BUY</button>
                </div>

                {/*Pack 3*/}
                <div className="pack-card">
                    <img src={Taltech} className="pack-image" />
                    <p className="pack-price">0.00 KarBux </p>
                    <button className="buy-button" onClick={() => handleBuy(0, "Taltech")}>BUY</button>
                </div>

                {/*Pack 4*/}
                <div className="pack-card">
                    <img src={Teachers} className="pack-image" />
                    <p className="pack-price">4.00 KarBux</p>
                    <button className="buy-button" onClick={() => handleBuy(400, "Teachers")}>BUY</button>
                </div>
            </div>

            {/* Display Error Message */}
            {message && <div className="error-message">{message}</div>}
        </div>
    );
};

export default Shop;

