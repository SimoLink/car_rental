import React from 'react';
import { useLocation, Navigate } from 'react-router-dom';
import { useUser } from '../pages/UserContext.tsx';

interface RequireProfileCompletionProps {
    children: React.ReactNode;
}

const RequireProfileCompletion: React.FC<RequireProfileCompletionProps> = ({ children }) => {
    const { isLoading, isProfileComplete, dbUser } = useUser();
    const location = useLocation();

    console.log("RequireProfileCompletion check:", { isLoading, isProfileComplete, dbUser, path: location.pathname });

    if (isLoading) {
        return <div className="text-center mt-5"><p>Loading session...</p></div>;
    }

    if (isProfileComplete || !dbUser) {
        return <>{children}</>;
    }

    const userEditPath = `/ui/users/${dbUser.id}/edit`;

    if (location.pathname === userEditPath) {
        return <>{children}</>;
    }

    return <Navigate to={userEditPath} state={{ from: location }} replace />;
};

export default RequireProfileCompletion;
