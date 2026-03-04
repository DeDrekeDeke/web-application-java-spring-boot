import { createContext, useCallback, useContext, useEffect, useState, useMemo } from "react";

const AuthContext = createContext(
  {isAuthenticated: false, loading: true, user: null}
);

const AuthProvider = ({ children }) => {
  const [user, setUser] = useState({isAuthenticated: false, loading: true, user: null, token: null})

  const getUserInfo = async () => {

    const token = localStorage.getItem("token")

    if(!token) {
      setUser({isAuthenticated: false, loading: false, user: null})
      return;
    }
    const response = await fetch("/api/auth/session", {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                    })


    const data = await response.json()

    if (!response.ok) {
      setUser({isAuthenticated: false, loading: false, user: null})
      localStorage.removeItem("token")
      return

    }

    setUser({isAuthenticated: true, loading: false, user: data, token});
  }

  const updateBalance = useCallback((offset, isForCard) => {
    setUser(prevState => {

        if (!prevState.isAuthenticated) {
          return prevState
        }
        let freeToday = prevState.user.freeToday
        let balance = prevState.user.balance
        console.log(isForCard)
        if(offset < 0 && !isForCard) {
          const removedFromFreeToday = Math.max(-freeToday, offset)
          freeToday += removedFromFreeToday
          offset -= removedFromFreeToday
        }
        balance += offset
        return {
            ...prevState,
            user: { ...prevState.user, freeToday, balance }
        };
    });
  }, []);

  async function login(username, password) {


    const response = await fetch("/api/auth/signin", {
                      method: 'POST',
                      headers: {
                          'Content-Type': 'application/json'
                      },
                      body: JSON.stringify({
                          'username' : username,
                          'password' : password,
                      }),
                    });
    const data = await response.json();
    if (!response.ok) {
      throw new Error(data.message)
    }

    localStorage.setItem("token", data["token"])
    getUserInfo()
  }

  async function logout() {
    localStorage.removeItem("token")
    setUser({isAuthenticated: false, user: null, loading: false})
  }

  useEffect(() => {
    getUserInfo()
  }, [])


  const contextValue = useMemo(() => ({
    ...user,
    login,
    logout,
    updateBalance
  }), [user, updateBalance]);


  return (
    <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>
  );
};



const useAuth = () => {
  return useContext(AuthContext)
};

export { AuthProvider, useAuth };
