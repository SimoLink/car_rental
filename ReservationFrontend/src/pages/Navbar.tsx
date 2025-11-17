import { Link, NavLink } from 'react-router-dom';
import { useUser } from "./UserContext.tsx";
import 'bootstrap-icons/font/bootstrap-icons.css';

const API_GATEWAY = "http://localhost:8084";

const Navbar = () => {
    const { keycloakUser, dbUser, isLoading } = useUser();

    if (isLoading) {
        return (
            <nav className="navbar navbar-expand navbar-dark fixed-top w-100 app-navbar-dark-custom">
                <div className="container-fluid">
                    <Link className="navbar-brand" to="/">Homepage</Link>
                </div>
            </nav>
        );
    }

    const preferredUsername = keycloakUser?.principal?.attributes?.preferred_username;

    const displayName = (dbUser?.name && dbUser.name.trim() !== '')
        ? dbUser.name
        : (preferredUsername ?? dbUser?.email ?? "User");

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
        <nav className="navbar navbar-expand navbar-dark fixed-top w-100 app-navbar-dark-custom">
            <div className="container-fluid">
                <NavLink className="navbar-brand" to="/ui/" end>Homepage</NavLink>

                <div className="collapse navbar-collapse" id="navbarNav">
                    <ul className="navbar-nav me-auto">
                        <li className="nav-item">
                            <NavLink className="nav-link" to="/ui/models">Models</NavLink>
                        </li>
                        {(isManager || isStaff || isFleet) && (
                            <li className="nav-item">
                                <NavLink className="nav-link" to="/ui/vehicles">Vehicles</NavLink>
                            </li>
                        )}
                        {(isManager || isStaff || isFleet) && (
                            <li className="nav-item">
                                <NavLink className="nav-link" to="/ui/tracking">Tracking</NavLink>
                            </li>
                        )}
                        {(isManager || isStaff || isCustomer) && (
                            <li className="nav-item">
                                <NavLink className="nav-link" to="/ui/reservations">Reservations</NavLink>
                            </li>
                        )}
                        {isManager && (
                            <li className="nav-item">
                                <NavLink className="nav-link" to="/ui/users">Users</NavLink>
                            </li>
                        )}
                        {isManager && (
                            <li className="nav-item">
                                <NavLink className="nav-link" to="/ui/analytics">Analytics</NavLink>
                            </li>
                        )}
                        {(isManager || isStaff || isFleet) && (
                            <li className="nav-item">
                                <NavLink className="nav-link" to="/ui/maintenance">Maintenances</NavLink>
                            </li>
                        )}
                    </ul>
                    <ul className="navbar-nav ms-auto">
                        {isLoggedIn ? (
                            <>
                                <li className="nav-item">
                                    <NavLink className="nav-link profile-icon-link" to={`/ui/users/${dbUser.id}`}>
                                        <i className="bi bi-person-circle"></i>
                                    </NavLink>
                                </li>
                                <li className="nav-item">
                                    <span className="navbar-text text-light me-2">
                                        {displayName}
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
                                <button className="btn btn-primary" onClick={handleLogin}>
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