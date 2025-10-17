import { Routes, Route, } from 'react-router-dom';
import Homepage from './pages/Homepage'
import './App.css'
import ModelList from './pages/ModelList';
import Model from './pages/Model';
import VehicleList from "./pages/VehicleList.tsx";
import Vehicle from "./pages/Vehicle.tsx";
import MaintenanceList from "./pages/MaintenanceList.tsx";
import Maintenance from "./pages/Maintenance.tsx";
import NoteList from "./pages/NoteList.tsx";
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import ReservationList from "./pages/ReservationList.tsx";
import ReservationDetail from "./pages/ReservationDetail.tsx";
import ReservationEdit from "./pages/ReservationEdit.tsx";
import AddReservation from "./pages/AddReservation.tsx";
import Navbar from "./pages/Navbar.tsx";
import AddUser from "./pages/AddUser.tsx";
import UserDetail from "./pages/UserDetail.tsx";
import UserList from "./pages/UserList.tsx";
import UserEdit from "./pages/UserEdit.tsx";
import AddPayment from "./pages/AddPayment.tsx";
import PaymentDetails from "./pages/PaymentDetails.tsx";
import PaymentSuccess from "./pages/PaymentSuccess.tsx";
import PaymentFail from "./pages/PaymentFail.tsx";
import { useEffect } from 'react';
import { UserProvider } from './pages/UserContext.tsx';
import ProtectedRoute from "./pages/ProtectedRoute.tsx";
import RequireProfileCompletion from "./components/RequireProfileCompletion.tsx";
import VehicleTrackingDashboard from "./pages/VehicleTrackingDashboard.tsx";
import ReturnReservationPage from "./pages/ReturnReservationPage.tsx";

function App() {
    useEffect(() => { //mi serve per inizializzare il token CSRF
        const match = document.cookie.match(new RegExp('(^| )XSRF-TOKEN=([^;]+)'));
        if (!match) {
            fetch('http://localhost:8084/api/v1/init-csrf', { credentials: 'include' });
        }
    }, []);

    return (
        <UserProvider>
            <>
                <Navbar />
                <RequireProfileCompletion>
                <Routes>
                    <Route path="/" element={<Homepage />} />
                    <Route path="models" element={<ModelList />} />
                    <Route path="models/:modelId" element={<Model mode={'view'} />} />
                    <Route path="models/new" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><Model mode={'add'} /></ProtectedRoute>} />
                    <Route path='vehicles' element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER"]}><VehicleList /></ProtectedRoute> }/>
                    <Route path="vehicles/:vehicleId" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER"]}><Vehicle mode={'view'} /></ProtectedRoute>}/>
                    <Route path="vehicles/new" element={<ProtectedRoute allowedRoles={["FLEET_MANAGER"]}><Vehicle mode={'add'} /></ProtectedRoute>}/>
                    <Route path="/maintenance" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER"]}><MaintenanceList /></ProtectedRoute>} />
                    <Route path="/maintenance/new" element={<ProtectedRoute allowedRoles={["Manager", "FLEET_MANAGER"]}><Maintenance mode={'add'} /></ProtectedRoute>} />
                    <Route path="/maintenance/:maintenanceId" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER"]}><Maintenance mode={'view'} /></ProtectedRoute>} />
                    <Route path="vehicles/:vehicleId/notes" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER"]}><NoteList /></ProtectedRoute>}/>
                    <Route path="/reservations" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "Customer"]}><ReservationList /></ProtectedRoute>} />
                    <Route path="reservations/:id" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "Customer"]}><ReservationDetail /></ProtectedRoute>} />
                    <Route
                        path="reservations/:id/return"
                        element={
                            <ProtectedRoute allowedRoles={["Manager", "Staff"]}>
                                <ReturnReservationPage />
                            </ProtectedRoute>
                        }
                    />
                    <Route path="reservations/:id/edit" element={<ProtectedRoute allowedRoles={["Manager", "Staff"]}><ReservationEdit /></ProtectedRoute>} />
                    <Route path="reservations/new" element={<ProtectedRoute allowedRoles={["Staff", "Customer"]}><AddReservation /></ProtectedRoute>} />
                    <Route path="users/new" element={<ProtectedRoute allowedRoles={["Manager"]}><AddUser /></ProtectedRoute>} />
                    <Route path="users/:id" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "Customer", "FLEET_MANAGER"]}><UserDetail /></ProtectedRoute>} />
                    <Route path="/users" element={<ProtectedRoute allowedRoles={["Manager"]}><UserList /></ProtectedRoute>} />
                    <Route path="users/:id/edit" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "Customer", "FLEET_MANAGER"]}><UserEdit /></ProtectedRoute>} />                    <Route path="payment/:reservationId" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "Customer"]}><AddPayment /></ProtectedRoute>} />
                    <Route path="payment/details/:token" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER", "Customer"]}><PaymentDetails /></ProtectedRoute>} />
                    <Route path="payment/success/:token" element={<PaymentSuccess />} />
                    <Route path="payment/fail/:token" element={<ProtectedRoute allowedRoles={["Manager", "Staff", "FLEET_MANAGER", "Customer"]}><PaymentFail /></ProtectedRoute>} />
                    <Route
                        path="/tracking"
                        element={
                            <ProtectedRoute allowedRoles={["MANAGER", "STAFF", "FLEET_MANAGER"]}>
                                <VehicleTrackingDashboard />
                            </ProtectedRoute>
                        }
                    />

                    <Route path="*" element={<h1>Page not found</h1>} />
                </Routes>
                </RequireProfileCompletion>
                <ToastContainer position="top-right" autoClose={5000} />
            </>
        </UserProvider>
    )
}

export default App

