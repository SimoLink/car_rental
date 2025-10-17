import { Link } from 'react-router-dom';
import { useUser } from "./UserContext.tsx";

const API_GATEWAY = "http://localhost:8084";

const Navbar = () => {
    const { keycloakUser, dbUser, isLoading } = useUser();

    if (isLoading) {
        return (
            <nav className="navbar navbar-expand navbar-dark bg-dark fixed-top w-100">
                <div className="container-fluid">
                    <Link className="navbar-brand" to="/">Homepage</Link>
                </div>
            </nav>
        );
    }

    const preferredUsername = keycloakUser?.principal?.attributes?.preferred_username;

    const userRole = dbUser?.role;
    const isManager = userRole === "MANAGER";
    const isStaff = userRole === "STAFF";
    const isFleet = userRole === "FLEET_MANAGER";
    const isCustomer = userRole === "CUSTOMER";

    const handleLogin = () => {
        window.location.href = `${API_GATEWAY}/oauth2/authorization/keycloak`;
    };

    const handleLogout = () => {
        window.location.href = `${API_GATEWAY}/logout`;
    };

    const isLoggedIn = !!keycloakUser && !!dbUser;

    return (
        <nav className="navbar navbar-expand navbar-dark bg-dark fixed-top w-100">
            <div className="container-fluid">
                <Link className="navbar-brand" to="/ui/">Homepage</Link>
                <div className="collapse navbar-collapse" id="navbarNav">
                    <ul className="navbar-nav me-auto">
                        <li className="nav-item">
                            <Link className="nav-link" to="/ui/models">Models</Link>
                        </li>
                        {(isManager || isStaff || isFleet) && (
                            <li className="nav-item">
                                <Link className="nav-link" to="/ui/vehicles">Vehicles</Link>
                            </li>
                        )}
                        {(isManager || isStaff || isFleet) && (
                            <li className="nav-item">
                                <Link className="nav-link" to="/ui/tracking">Tracking</Link>
                            </li>
                        )}
                        {(isManager || isStaff || isCustomer) && (
                            <li className="nav-item">
                                <Link className="nav-link" to="/ui/reservations">Reservations</Link>
                            </li>
                        )}
                        {isManager && (
                            <li className="nav-item">
                                <Link className="nav-link" to="/ui/users">Users</Link>
                            </li>
                        )}
                        {(isManager || isStaff || isFleet) && (
                            <li className="nav-item">
                                <Link className="nav-link" to="/ui/maintenance">Maintenances</Link>
                            </li>
                        )}
                    </ul>
                    <ul className="navbar-nav ms-auto">
                        {isLoggedIn ? (
                            <>
                                <li className="nav-item">
                                    <Link className="nav-link" to={`/ui/users/${dbUser.id}`}>Profile</Link>                                </li>
                                <li className="nav-item">
                                    <span className="navbar-text text-light me-2">
                                        Welcome, {preferredUsername ?? dbUser?.email ?? "User"}!
                                    </span>
                                </li>
                                <li className="nav-item">
                                    <button className="btn btn-outline-light" onClick={handleLogout}>
                                        Logout
                                    </button>
                                </li>
                            </>
                        ) : (
                            <li className="nav-item">
                                <button className="btn btn-outline-light" onClick={handleLogin}>
                                    Login
                                </button>
                            </li>
                        )}
                    </ul>
                </div>
            </div>
        </nav>
    );
};

export default Navbar;