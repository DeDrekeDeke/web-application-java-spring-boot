import {useState} from "react";
import { useNavigate } from "react-router-dom";
import './GetPack.css';
import "bootstrap/dist/css/bootstrap.css";
import NavBar from "../components/NavBar";
import packImage from '../images/Karttech_mystery.png';
import {GetToken, SaveCode} from "./TokenVerifier";
import { useCollection } from './CollectionContext';

const GetPack = () => {
    const [code, setCode] = useState("");
    const [error, setError] = useState("");
    const navigate = useNavigate();
    const { setCollection} = useCollection("")
    const token = GetToken();
    let serviceAddress = "http://127.0.0.1:8080/"
    const submitCode = () => {
        const check_redeem_code = async () => {
            try {
                const response = await fetch(serviceAddress + 'nexus/0', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        'operation' : 'check_redeem_code',
                        'token' : token,
                        'redeem_code' : code,
                    }),
                });
                if (!response.ok) {
                    navigate("../login");
                    return
                }
                const data = await response.json();
                console.log(data['result'])
                if (data['result'] === 'Incorrect code') {
                    setError("Incorrect code")
                    return;
                }
                if (data['result'] === 'Code already used') {
                    setError("Code already used")
                    return;
                }
                if (data['result'] === 'error') {
                    setError("Incorrect code")
                    return;
                }
                if (data['result'] === 'Code can be redeemed') {
                    SaveCode(code)
                    setCode(code)
                    navigate('../packshowcase');
                }

            } catch (error) {
                navigate("../login");
            }
        };
        check_redeem_code().then()
        setError("");
        setCollection("")
    };

    return (
        <>
            <div className="get-pack-container">
                <div className="gradient-bg">
                    <div className="main-content">
                        <div className="get-pack-text">
                            <div className="promo-text-row get-a">
                                <span className="large-text">GET</span>
                                <span className="large-text">A</span>
                            </div>
                            <div className="promo-text-row free">
                                <span className="largest-text">FREE</span>
                            </div>
                            <div className="promo-text-row pack">
                                <span className="large-text">PACK</span>
                            </div>
                        </div>
                        <div className="pack-image">
                            <img src={packImage} alt="Pack Image" />
                        </div>
                    </div>
                    <div className="code-input-container">
                        <p>Enter code below:</p>
                        <input
                            type="text"
                            placeholder="Code"
                            value={code}
                            onChange={(e) => setCode(e.target.value)}
                        />
                        <button onClick={submitCode}>Submit</button>
                        {error && <p className="feedback error">{error}</p>}
                        <p className="note">
                            NB! Code for a pack will be found at your classes.
                        </p>
                    </div>
                </div>
            </div>
        </>
    );
};

export default GetPack;

