import {useNavigate} from "react-router-dom";
import {useLayoutEffect, useRef} from "react";
import {GetToken, VerifyToken} from "./TokenVerifier";

const NoPage = () => {
    const navigate = useNavigate();
    const initialized = useRef(false)
    useLayoutEffect(() => {
        if (!initialized.current) {
            initialized.current = true
            const check = async () => {
                if (await VerifyToken(GetToken()) === false) {
                    navigate("../login");
                }
            };
            check().then();
        }
    }, [navigate]);
    navigate("../");
    return <h1>404!</h1>;
};
export default NoPage;