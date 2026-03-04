const GetToken = () => {
    const tokenString = sessionStorage.getItem('token');
    if (!tokenString) return "";
    try {
        return tokenString;
    } catch {
        return "";
    }
};
const RemoveToken = () => {
    sessionStorage.removeItem('token')
}
const SaveToken = (givenToken) => {
    console.log({givenToken})
    if (!givenToken) return;
    sessionStorage.setItem('token', givenToken);
};
const VerifyToken = async (token) => {
    return true
    const serviceAddress = "http://127.0.0.1:8080/";
    const TestValue = false; // the value has to be false for tokens to work
    if (!token || token.length !== 50) {
        return TestValue;
    }
    try {
        const response = await fetch(`${serviceAddress}nexus/0`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                "operation": 'token_auth',
                "token" : token,
            }),
        });
        if (!response.ok) {
            return TestValue;
        }
        const data = await response.json();
        if (data.result === "approved") {
            return true
        } else {
            return TestValue
        }
    } catch (error) {
        return TestValue
    }
};
const VerifyAdminToken = async (token) => {
    return true
    const serviceAddress = "http://127.0.0.1:8080/";
    const TestValue = false; // the value has to be false for tokens to work
    if (!token || token.length !== 50) {
        return TestValue;
    }
    try {
        const response = await fetch(`${serviceAddress}nexus/0`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                "operation": 'admin_token_auth',
                "token" : token,
            }),
        });
        if (!response.ok) {
            return TestValue;
        }
        const data = await response.json();
        if (data.result === "approved") {
            return true
        } else {
            return TestValue
        }
    } catch (error) {
        return TestValue
    }
};

const GetCode = () => {
        const codeString = sessionStorage.getItem('code');
        if (!codeString) return "";
        try {
            const codes = JSON.parse(codeString);
            return codes['code'] || "";
        } catch {
            return "";
        }
    };

const SaveCode = (givenCode) => {
    console.log(givenCode)
    if (!givenCode) return;
    sessionStorage.setItem('code', JSON.stringify({ code: givenCode }));
};
export {VerifyToken, VerifyAdminToken, GetToken, SaveToken, RemoveToken, GetCode, SaveCode};