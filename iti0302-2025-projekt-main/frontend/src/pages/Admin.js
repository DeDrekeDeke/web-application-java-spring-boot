import React, { useLayoutEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import './Home.css';
import './Login.css';
import "bootstrap/dist/css/bootstrap.css";
import '../components/promobutton.css';
import { VerifyAdminToken, GetToken } from "./TokenVerifier";

const Admin = () => {
    const navigate = useNavigate();
    const initialized = useRef(false);
    const [code, setCode] = useState("")
    const [hours, setHours] = useState(0)
    const [minutes, setMinutes] = useState(0)
    useLayoutEffect(() => {
        if (!initialized.current) {
            initialized.current = true;
            const check = async () => {
                if (await VerifyAdminToken(GetToken()) === false) {
                    navigate("../login");
                }
            };
            check().then();
        }
    }, [navigate]);
    const token = GetToken();
    let serviceAddress = "http://127.0.0.1:8080/"
    const handleHoursChange = (e) => {
        const hours = e.target.value
        setHours(parseInt(hours))
        
    }   
    const handleMinutesChange = (e) => {
        const minutes = e.target.value
        setMinutes(parseInt(minutes))
        
    }   
    const handleButtonClick = (e) => {
        e.preventDefault()
        console.log(hours)
        const get_inventory = async () => {
            try {
                const response = await fetch(serviceAddress + 'nexus/0', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        'operation' : 'generate_redeem_code',
                        'token' : token,
                        'hour' : hours,
                        'minute' : minutes,
                    }),
                });
                if (!response.ok) {
                    navigate("../login");
                    return
                }
                const data = await response.json();
                setCode(data['result'])          
    
            } catch (error) {
                navigate("../login");
            }
        };
        get_inventory().then()
    };


    return (
    <>
    <p className="flex items-center justify-center text-2xl font-bold text-white">{code}</p>
    <form className="forms" onSubmit={handleButtonClick}>
            <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Hours</label>
                        <div className="relative">
                            <input
                                type="text"
                                placeholder="Enter hours"
                                value={hours}
                                onChange={handleHoursChange}
                                className="text-black"
                            />
                    </div>
                </div>
            </div>
            <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Minutes</label>
                        <div className="relative">
                            <input
                                type="text"
                                placeholder="Enter minutes"
                                value={minutes}
                                onChange={handleMinutesChange}
                                className="text-black"
                            />
                    </div>
                </div>
            </div>
        <p><input className="submit" type="submit" value="Generate Code"/></p>
        </form>
    </>
    );
};

export default Admin;
