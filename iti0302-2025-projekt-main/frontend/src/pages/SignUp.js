import { useState } from "react";
import { NavLink, useNavigate } from 'react-router-dom';
import './Login.css';
import './Home.css';
import { CheckCircle2, XCircle } from 'lucide-react'

function SignUp() {
    const navigate = useNavigate();
    const [showPassword, setShowPassword] = useState(false)
    const [showRepeatPassword, setShowRepeatPassword] = useState(false)
    const togglePasswordVisibility = () => {
        setShowPassword((prev) => !prev);
        setShowRepeatPassword((prev) => !prev);
      };
    const [nickname, setNickname] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [repeat_password, setRepeatPassword] = useState("");
    const [errors, setErrors] = useState({
        nickname: "",
        email: "",
        password: "",
        repeat_password: "",
    })
    const [NicknameIsValid, setNicknameIsValid] = useState(true)
    const [EmailIsValid, setEmailIsValid] = useState(true)
    const [PasswordIsValid, setPasswordIsValid] = useState(true)
    const [RepeatPasswordIsValid, setRepeatPasswordIsValid] = useState(true)
    const handleNicknameChange = (e) => {
        const nickname = e.target.value
        setNickname(nickname)
        setNicknameIsValid(/^[a-zA-Z0-9]*$/.test(nickname))
    }
    const handleEmailChange = (e) => {
        const email = e.target.value
        setEmail(email)
        setEmailIsValid(/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email))

    }
    const handlePasswordChange = (e) => {
        const password = e.target.value
        setPassword(password)
        setPasswordIsValid(password.length >= 8)

    }
    const handleRepeatPasswordChange = (e) => {
        const repeat_password = e.target.value
        setRepeatPassword(repeat_password)
        setRepeatPasswordIsValid(repeat_password.length >= 8)

    }
    const handleSubmit = (event) => {
        event.preventDefault();
        const signup = async () => {
            try {
                const response = await fetch('/api/auth/signup', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        'username' : nickname,
                        'email' : email,
                        'password' : password,
                    }),
                });

                let responseJson = await response.json()
                console.log(responseJson)
                if (!response.ok) {
                    alert(responseJson.message);
                }
            } catch (error) {
                alert('Backend is down. Try again later.');
            }
        };
        const validateForm = () => {
            let isValid = true
            const newErrors = {
                nickname: "",
                email: "",
                password: "",
                repeat_password: "",
            }
            if (!nickname.trim()) {
                newErrors.nickname = "Nickname is required"
                isValid = false
            }

            if (!email.trim()) {
                newErrors.email = "Email is required"
                isValid = false
            }

            if (!password) {
                newErrors.password = "Password is required"
                isValid = false
            }

            if (!repeat_password) {
                newErrors.repeat_password = "Please repeat your password"
                isValid = false
            } else if (password !== repeat_password) {
                newErrors.repeat_password = "Passwords do not match"
                isValid = false
            }
            setErrors(newErrors)
            return isValid
        }
        if (validateForm()) {
            signup().then();
            navigate("../login")
        }

    }

    return (
        <>
        <form className="forms" onSubmit={handleSubmit}>
            <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Nickname</label>
                        <div className="relative">
                            <input
                                type="text"
                                placeholder="Enter nickname"
                                value={nickname}
                                onChange={handleNicknameChange}
                                className={`input_field ${!NicknameIsValid && nickname !== '' ? 'border-2 border-red-500' : ''}`}
                            />
                            {nickname !== '' && (
                                <div className="inline-block content-center">
                                    {NicknameIsValid ? (
                                        <CheckCircle2 className="h-5 w-5 text-green-500 ml-2" />
                                    ) : (
                                        <XCircle className="h-5 w-5 text-red-500 ml-2" />
                                    )}
                                </div>
                            )}
                    </div>
                </div>
                {!NicknameIsValid && nickname !== '' && (<p className="text-sm text-red-500 mt-0.5" role="alert">Nickname must contain only numbers and letters.</p>)}
                {errors.nickname && <p className="text-red-500 text-sm">{errors.nickname}</p>}
            </div>
            <br/>
            <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Enter email</label>
                        <div className="relative">
                            <input
                                type="text"
                                placeholder="uni-id@taltech.ee"
                                value={email}
                                onChange={handleEmailChange}
                                className={`input_field ${!EmailIsValid && email !== '' ? 'border-2 border-red-500' : ''}`}
                            />
                            {email !== '' && (
                                <div className="inline-block content-center">
                                    {EmailIsValid ? (
                                        <CheckCircle2 className="h-5 w-5 text-green-500 ml-2" />
                                    ) : (
                                        <XCircle className="h-5 w-5 text-red-500 ml-2" />
                                    )}
                                </div>
                            )}
                    </div>
                </div>
                {!EmailIsValid && email !== '' && (<p className="text-sm text-red-500 mt-0.5" role="alert">Invalid email format</p>)}
                {errors.email && <p className="text-red-500 text-sm">{errors.email}</p>}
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
                    </div>
                </div>
                {!PasswordIsValid && password !== '' && (<p className="text-sm text-red-500 mt-0.5" role="alert">Password must be at least 8 characters long</p>)}
                {errors.password && <p className="text-red-500 text-sm">{errors.password}</p>}
            </div>
        <br/>
        <div className="w-full max-w-sm space-y-4 ">
                <div className="space-y-2">
                    <label htmlFor="alphanumeric-input">Repeat Password</label>
                        <div className="relative">
                            <input
                                type={showRepeatPassword ? 'text' : 'password'}
                                placeholder="Repeat your password"
                                value={repeat_password}
                                onChange={handleRepeatPasswordChange}
                                className={`input_field ${!RepeatPasswordIsValid && repeat_password !== '' ? 'border-2 border-red-500' : ''}`}
                            />
                            {!RepeatPasswordIsValid && repeat_password !== '' && (<p className="text-sm text-red-500 mt-0.5" role="alert">Password must be at least 8 characters long</p>)}
                            {errors.repeat_password && <p className="text-red-500 text-sm">{errors.repeat_password}</p>}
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
        </div>
        <p><input className="submit" type="submit" value="Register account"/></p>
        <NavLink to="../login">Log In</NavLink>
        </form>
        </>

    )
}

export default SignUp;