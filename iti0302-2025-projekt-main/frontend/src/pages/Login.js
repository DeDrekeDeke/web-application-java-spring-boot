import { useState } from "react";
import { NavLink } from 'react-router-dom';
import './Login.css';
import './Home.css';
import { useAuth } from "../contexts/authProvider";

function Login() {

    const {login} = useAuth()

    const [showPassword, setShowPassword] = useState(false)
    const togglePasswordVisibility = () => {
        setShowPassword(!showPassword)
    }
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [errors, setErrors] = useState({
        username: "",
        password: "",
    })
    const [PasswordIsValid, setPasswordIsValid] = useState(true)
    const handleUsernameChange = (e) => {
        const username = e.target.value
        setUsername(username)

    }
    const handlePasswordChange = (e) => {
        const password = e.target.value
        setPassword(password)
        setPasswordIsValid(password.length >= 8)
    }
    const handleSubmit = (event) => {
        event.preventDefault();
        const validateForm = () => {
            let isValid = true
            const newErrors = {
                username: "",
                password: "",
            }
            if (!username.trim()) {
                newErrors.username = "Username is required"
                isValid = false
            }
            if (!password) {
                newErrors.password = "Password is required"
                isValid = false
            } else if (password.length < 8) {
                newErrors.password = "Password must be at least 8 characters long"
                isValid = false
            }
            setErrors(newErrors)
            return isValid
        }
        if (validateForm()) {
            login(username, password).then(() => {

            }).catch((error) => {
                alert(error)
            })
        }
    }
    return (
        <>
        <form className="forms" onSubmit={handleSubmit}>
        <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Enter username</label>
                        <div className="relative">
                            <input
                                type="text"
                                placeholder="user"
                                value={username}
                                onChange={handleUsernameChange}
                                className={`input_field ${username === '' ? 'border-2 border-red-500' : ''}`}
                            />
                    </div>
                </div>
                {errors.username && <p className="text-red-500 text-sm">{errors.username}</p>}
            </div>
        <br/>
            <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Password</label>
                        <div className="relative">
                            <input
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Enter your password"
                                value={password}
                                onChange={handlePasswordChange}
                                className={`input_field ${!PasswordIsValid && password !== '' ? 'border-2 border-red-500' : ''}`}
                            />
                           <div className="flex items-center mt-2">
                                <input
                                    type="checkbox"
                                    id="show-password"
                                    checked={showPassword}
                                    onChange={togglePasswordVisibility}
                                    className="h-4 w-4 appearance-none bg-[#1e1e1e] border border-gray-500 rounded checked:bg-blue-500 focus:ring-offset-0 cursor-pointer"
                                    aria-label={showPassword ? 'Hide password' : 'Show password'}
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
                {!PasswordIsValid && password !== '' && (<p className="text-sm text-red-500 mt-0.5" role="alert">Password must be at least 8 characters long</p>)}
                {errors.password && <p className="text-red-500 text-sm">{errors.password}</p>}
            </div>
        <p><input className="submit" type="submit" value="Sign in"/></p>
        <NavLink to="../signup">Sign Up</NavLink>
        <NavLink to="/request-password-reset" className="text-blue-500 hover:underline block text-center mt-2">
            Forgot Password?
        </NavLink>
        </form>
        </>
    )
}

export default Login;