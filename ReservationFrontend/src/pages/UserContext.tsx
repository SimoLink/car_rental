import React, {createContext, useContext, useState, useEffect, useCallback} from "react";
import { User } from "../utils/interfaces";
import API from "../service/API";

export interface IUserContext {
    keycloakUser: any | null;
    dbUser: User | null;
    isProfileComplete: boolean;
    isLoading: boolean;
    refreshUser: () => Promise<void>;
}

export const UserContext = createContext<IUserContext | undefined>(undefined);

export function UserProvider({ children }: { children: React.ReactNode }) {
    const [isLoading, setIsLoading] = useState(true);
    const [authData, setAuthData] = useState<{
        keycloakUser: any | null;
        dbUser: User | null;
        isProfileComplete: boolean;
    }>({
        keycloakUser: null,
        dbUser: null,
        isProfileComplete: false,
    });

    const checkUser = useCallback(async () => {
        setIsLoading(true);
        try {
            const res = await fetch("http://localhost:8084/user/me", { credentials: "include" });
            const keycloakData = await res.json();

            if (keycloakData.principal === "anonymousUser" || keycloakData.name === "anonymousUser") {
                setAuthData({
                    keycloakUser: null, dbUser: null, isProfileComplete: true
                });
                return;
            }

            const keycloakId = keycloakData.principal?.attributes?.sub;
            if (!keycloakId) throw new Error("Keycloak user ID not found.");

            const userFromDb = await API.getUser(keycloakId);
            const profileComplete = !!userFromDb.name && userFromDb.name.trim() !== '';

            setAuthData({
                keycloakUser: keycloakData,
                dbUser: userFromDb,
                isProfileComplete: profileComplete,
            });

        } catch (error) {
            console.error("Authentication check failed:", error);
            setAuthData({
                keycloakUser: null, dbUser: null, isProfileComplete: true
            });
        } finally {

            setIsLoading(false);
        }
    }, []);

    useEffect(() => {
        void checkUser();
    }, [checkUser]);

    const contextValue: IUserContext = {
        ...authData,
        isLoading,
        refreshUser: checkUser,
    };


    return (
        <UserContext.Provider value={contextValue}>{children}</UserContext.Provider>
    );
}

export function useUser(): IUserContext {
    const context = useContext(UserContext);
    if (context === undefined) {
        throw new Error("useUser must be used within a UserProvider");
    }
    return context;
}