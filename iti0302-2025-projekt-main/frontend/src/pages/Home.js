import { useNavigate } from "react-router-dom";
import './Home.css';
import "bootstrap/dist/css/bootstrap.css";
import packImage from '../images/Karttech_mystery.png';
import '../components/promobutton.css';

const Home = () => {
    const navigate = useNavigate();

    const handleButtonClick2 = () => {
        navigate("../shop");
    };

    return (
        <div className="home-background">
            <div className="promo-container">
                {/* Second Promo Card */}
                <div className="promo-card">
                    <div className="promo-text">
                        <span className="large-text">GO TO THE</span>
                        <span className="largest-text">SHOP</span>
                    </div>
                    <img src={packImage} alt="Shop" className="promo-image" />
                    <button className="promo-button" onClick={handleButtonClick2}>
                        Shop
                    </button>
                </div>
            </div>
        </div>
    );
};

export default Home;
