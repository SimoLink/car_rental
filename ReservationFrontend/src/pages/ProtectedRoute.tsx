import React from "react";
import { Navigate } from "react-router-dom";
import { useUser } from "./UserContext.tsx";
import { Role } from "../utils/interfaces.ts";


function isRoleAllowed(userRole: Role | undefined, allowedRoles: string[]): boolean {
    if (!userRole) {
        return false;
    }
    return allowedRoles.some(allowedRole => allowedRole.toUpperCase() === userRole.toUpperCase());
}

const ProtectedRoute = ({
                            children,
                            allowedRoles,
                        }: {
    children: React.ReactNode;
    allowedRoles: string[];
}) => {
    const { dbUser, isLoading } = useUser();

    if (isLoading) {
        return <div className="text-center mt-5"><p>Verifying permissions...</p></div>;
    }

    if (!dbUser) {
        return <Navigate to="/ui/" replace />;
    }

    if (!isRoleAllowed(dbUser.role, allowedRoles)) {
        return (
            <div className="container mt-4">
                <h2 className="text-danger p-4 text-center">
                    You do not have permission to access this page.
                </h2>
                <p className="text-center">
                    Your current role is <strong>{dbUser.role}</strong>. This page requires one of the following roles: {allowedRoles.join(", ")}.
                </p>
            </div>
        );
    }

    return <>{children}</>;
};

export default ProtectedRoute;
