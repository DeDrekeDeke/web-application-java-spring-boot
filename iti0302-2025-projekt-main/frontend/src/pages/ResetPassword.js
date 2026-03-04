import { useState, useEffect } from "react";
import { NavLink, useSearchParams, useNavigate } from 'react-router-dom';
import './Login.css';
import './Home.css';

function ResetPassword() {
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();
    const token = searchParams.get('token');

    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);
    const [loading, setLoading] = useState(false);
    const [passwordIsValid, setPasswordIsValid] = useState(true);

    useEffect(() => {
        if (!token) {
            setError("Invalid reset link");
        }
    }, [token]);

    const handlePasswordChange = (e) => {
        const password = e.target.value;
        setNewPassword(password);
        setPasswordIsValid(password.length >= 8);
        setError("");
    };

    const handleConfirmPasswordChange = (e) => {
        setConfirmPassword(e.target.value);
        setError("");
    };

    const togglePasswordVisibility = () => {
        setShowPassword(!showPassword);
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        if (!newPassword) {
            setError("Password is required");
            return;
        }

        if (newPassword.length < 8) {
            setError("Password must be at least 8 characters long");
            return;
        }

        if (newPassword !== confirmPassword) {
            setError("Passwords do not match");
            return;
        }

        setLoading(true);
        setError("");

        try {
            const response = await fetch('/api/auth/recoveries', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    token: token,
                    newPassword: newPassword
                })
            });

            const data = await response.json();

            if (response.ok) {
                setSuccess(true);
                setTimeout(() => {
                    navigate('/login');
                }, 2000);
            } else {
                setError(data.message || "Failed to reset password");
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
                        Password Reset Successful!
                    </h2>
                    <p className="text-gray-300">
                        Redirecting to login page...
                    </p>
                </div>
            </div>
        );
    }

    if (!token) {
        return (
            <div className="forms">
                <div className="w-full max-w-sm space-y-4">
                    <h2 className="text-2xl font-bold text-red-500">
                        Invalid Reset Link
                    </h2>
                    <NavLink to="/login" className="text-blue-500 hover:underline">
                        Back to Login
                    </NavLink>
                </div>
            </div>
        );
    }

    return (
        <form className="forms" onSubmit={handleSubmit}>
            <div className="w-full max-w-sm space-y-4">
                <h2 className="text-2xl font-bold">Create New Password</h2>

                <div className="space-y-2">
                    <label htmlFor="new-password">New Password</label>
                    <div className="relative">
                        <input
                            id="new-password"
                            type={showPassword ? 'text' : 'password'}
                            placeholder="Enter new password"
                            value={newPassword}
                            onChange={handlePasswordChange}
                            className={`input_field ${!passwordIsValid && newPassword !== '' ? 'border-2 border-red-500' : ''}`}
                            disabled={loading}
                        />
                    </div>
                </div>

                {!passwordIsValid && newPassword !== '' && (
                    <p className="text-sm text-red-500" role="alert">
                        Password must be at least 8 characters long
                    </p>
                )}

                <div className="space-y-2">
                    <label htmlFor="confirm-password">Confirm Password</label>
                    <div className="relative">
                        <input
                            id="confirm-password"
                            type={showPassword ? 'text' : 'password'}
                            placeholder="Confirm new password"
                            value={confirmPassword}
                            onChange={handleConfirmPasswordChange}
                            className={`input_field ${confirmPassword && newPassword !== confirmPassword ? 'border-2 border-red-500' : ''}`}
                            disabled={loading}
                        />
                        <div className="flex items-center mt-2">
                            <input
                                type="checkbox"
                                id="show-password"
                                checked={showPassword}
                                onChange={togglePasswordVisibility}
                                className="h-4 w-4 appearance-none bg-[#1e1e1e] border border-gray-500 rounded checked:bg-blue-500 focus:ring-offset-0 cursor-pointer"
                            />
                            <label
                                htmlFor="show-password"
                                className="ml-2 text-sm text-gray-500 cursor-pointer"
                            >
                                Show Password
                            </label>
                        </div>
                    </div>
                </div>

                {confirmPassword && newPassword !== confirmPassword && (
                    <p className="text-sm text-red-500" role="alert">
                        Passwords do not match
                    </p>
                )}

                {error && <p className="text-red-500 text-sm">{error}</p>}

                <input
                    className="submit"
                    type="submit"
                    value={loading ? "Resetting..." : "Reset Password"}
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

export default ResetPassword;