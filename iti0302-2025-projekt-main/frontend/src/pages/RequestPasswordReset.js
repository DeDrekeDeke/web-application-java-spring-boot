import { useState } from "react";
import { NavLink } from 'react-router-dom';
import './Login.css';
import './Home.css';

function RequestPasswordReset() {
    const [username, setUsername] = useState("");
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);
    const [loading, setLoading] = useState(false);
    const [maskedEmail, setMaskedEmail] = useState("");

    const handleUsernameChange = (e) => {
        setUsername(e.target.value);
        setError("");
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        
        if (!username.trim()) {
            setError("Username is required");
            return;
        }

        setLoading(true);
        setError("");

        try {
            const response = await fetch(
                `/api/auth/recoverytokens?username=${username}`,
                { method: 'GET' }
            );

            const data = await response.json();

            if (response.ok) {
                setSuccess(true);
                setMaskedEmail(data.maskedEmail || "");
            } else {
                setError(data.message || "Failed to send recovery token");
            }
        } catch (error) {
            setError("An error occurred. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    if (success) {
        return (
            <div className="forms">
                <div className="w-full max-w-sm space-y-4">
                    <h2 className="text-2xl font-bold text-green-500">
                        Check Your Email 
                    </h2>
                    <p className="text-gray-300">
                        A password reset link has been sent to your email address
                        {maskedEmail && (
                            <>
                                {" "}
                                <span className="font-semibold text-blue-400">
                                    {maskedEmail}
                                </span>
                            </>
                        )}
                    </p>
                    <NavLink 
                        to="/login" 
                        className="text-blue-500 hover:underline"
                    >
                        Back to Login
                    </NavLink>
                </div>
            </div>
        );
    }

    return (
        <form className="forms" onSubmit={handleSubmit}>
            <div className="w-full max-w-sm space-y-4">
                <h2 className="text-2xl font-bold">Reset Password</h2>
                <p className="text-gray-400">
                    Enter your username to receive a password reset link
                </p>
                
                <div className="space-y-2">
                    <label htmlFor="username-input">Username</label>
                    <div className="relative">
                        <input
                            id="username-input"
                            type="text"
                            placeholder="Enter your username"
                            value={username}
                            onChange={handleUsernameChange}
                            className={`input_field ${error ? 'border-2 border-red-500' : ''}`}
                            disabled={loading}
                        />
                    </div>
                </div>
                
                {error && (
                    <p className="text-red-500 text-sm">{error}</p>
                )}
                
                <input 
                    className="submit" 
                    type="submit" 
                    value={loading ? "Sending..." : "Send Reset Link"}
                    disabled={loading}
                />
                
                <NavLink 
                    to="/login" 
                    className="text-blue-500 hover:underline block text-center"
                >
                    Back to Login
                </NavLink>
            </div>
        </form>
    );
}

export default RequestPasswordReset;