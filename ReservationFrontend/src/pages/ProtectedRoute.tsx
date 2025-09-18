import { Navigate } from "react-router-dom";
import { useUser } from "./UserContext.tsx";
import React from "react";

function hasRole(user: any, allowedRoles: string[]) {
    return allowedRoles.some(
        (role) =>
            user?.principal?.attributes?.given_name?.toLowerCase() === role.toLowerCase()
    );
}

const ProtectedRoute = ({
                            children,
                            allowedRoles,
                        }: {
    children: React.ReactNode;
    allowedRoles: string[];
}) => {
    const user = useUser();

    if (user === undefined) {
        return <div>Loading...</div>;
    }

    if (!user) {
        return <Navigate to="/ui" replace />;
    }

    if (!hasRole(user, allowedRoles)) {
        return (
            <h2 className="text-danger p-4">
                You do not have permission to access this page. Try changing accounts with higher privileges.
            </h2>
        );
    }

    return children;
};

export default ProtectedRoute;
