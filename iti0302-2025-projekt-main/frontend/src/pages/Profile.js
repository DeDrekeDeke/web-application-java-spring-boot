import {NavLink, useNavigate} from "react-router-dom";
import { useAuth } from '../contexts/authProvider';

const Profile = () => {
    const {user, logout} = useAuth()
    const navigate = useNavigate()

    const handleButtonClick = () => {
        navigate("/")
        logout()
    };

    return (
        <>
            <div
            className="w-fit mx-auto mt-4 p-5 rounded-xl border border-purple-500/40 
            bg-gradient-to-b from-purple-900/60 to-black/40 
            backdrop-blur-sm text-white text-sm"
            >
                <p className="font-semibold text-lg">
                    Nickname: <span className="text-fuchsia-400">{user.username}</span>
                </p>
                <p className="text-violet-200">
                    Karbux: <span className="text-green-400">{(user.balance / 100).toFixed(2)}</span>
                </p>
            </div>
            <div className='nav-links'>
                <button className='nav-links' style={{maxHeight: 'max-content', backgroundColor: '#4F0063', border: 'solid #DB00FF 2px', borderRadius: '60px'}}  onClick={handleButtonClick}>Log Out</button>
            </div>
        </>
    );
}

export default Profile;