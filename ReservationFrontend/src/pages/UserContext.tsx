import React, { createContext, useContext, useState, useEffect } from "react";

export const UserContext = createContext<any>(undefined);

export function UserProvider({ children }: { children: React.ReactNode }) {
    const [user, setUser] = useState<any>(undefined);

    useEffect(() => {
        fetch("http://localhost:8084/user/me", { credentials: "include" })
            .then(res => res.json())
            .then(data => {
                if (
                    data.principal === "anonymousUser" ||
                    data.name === "anonymousUser"
                ) {
                    setUser(null);
                } else {
                    setUser(data);
                }
            })
            .catch(() => setUser(null));
    }, []);

    return (
        <UserContext.Provider value={user}>{children}</UserContext.Provider>
    );
}

export function useUser() {
    return useContext(UserContext);
}
