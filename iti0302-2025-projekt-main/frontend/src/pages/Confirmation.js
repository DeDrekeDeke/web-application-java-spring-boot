import {useLayoutEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {GetToken, VerifyToken} from "./TokenVerifier";

const Confirmation = () => {
    const [code, setCode] = useState("");
    const navigate = useNavigate();
    useLayoutEffect(()  => {
        const check = async () => {
            if (await VerifyToken(GetToken()).then() === false) {
                navigate("../login")
            }
        }
        check().then()
    }, [navigate]);
    const handleSubmit = (event) => {
        event.preventDefault();
        alert(`Access was: `)
    }
    return (
        <>
        <h1 style={{color: 'white'}}>Confirmation</h1> 
        <form className="forms" onSubmit={handleSubmit}>
            <label>Confirmation code
                <input placeholder="Code" className="input_field" type="text" value={code} onChange={(e) => setCode(e.target.value)}/>
            </label>
            <p><input className="submit" type="submit" value="Submit"/></p>
        </form>
        </>
    );
    };
  
  export default Confirmation;
