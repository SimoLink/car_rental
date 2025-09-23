import { Link } from 'react-router-dom';
import { useUser } from "./UserContext.tsx";

const API_GATEWAY = "http://localhost:8084";

const Navbar = () => {
    const user = useUser();
    const givenName = user?.principal?.attributes?.given_name;
    const preferredUsername = user?.principal?.attributes?.preferred_username;
    const isManager = givenName === "Manager";
    const isStaff = givenName === "Staff";
    const isFleet = givenName === "Fleet";
    const isCustomer = givenName === "Customer";

    const handleLogin = () => {
        window.location.href = `${API_GATEWAY}/oauth2/authorization/keycloak`;
    };

    const handleLogout = () => {
        window.location.href = `${API_GATEWAY}/logout`;
    };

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
                    </ul>
                    <ul className="navbar-nav ms-auto">
                        {user ? (
                            <>
                                <li className="nav-item">
                                    <span className="navbar-text text-light me-2">
                                        Welcome, {preferredUsername ?? "guest"}!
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
