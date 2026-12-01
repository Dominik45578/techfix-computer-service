import { Routes, Route, Navigate } from "react-router-dom";

import { Login } from "../pages/Login.jsx";
import { Register } from "../pages/Register.jsx";
import { ForgotPassword } from "../pages/ForgotPassword.jsx";
import { ResetPassword } from "../pages/ResetPassword.jsx";
import { ServiceDetails } from "../pages/ServiceDetails.jsx";
import {AccountProfile} from "../pages/AccountProfile.jsx"
import {ServiceTickets} from "../pages/ServiceTickets.jsx"
import {TicketDetails} from "../pages/TicketDetails.jsx";
import {TechnicianPanel} from "../pages/TechnicianPanel.jsx";
import  {Home} from "../pages/Home.jsx"

import ProtectedRoute from "./ProtectedRoutes.jsx";

export default function AppRoutes() {
    return (
        <Routes>
            <Route path="/" element={<Home/>} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/forgot-password" element={<ForgotPassword />} />
            <Route path="/reset-password" element={<ResetPassword />} />
            <Route path="/services/:id" element={<ServiceDetails />} />

            <Route element={<ProtectedRoute allowedRoles={["user", "admin"]} />}>
                <Route path="/account" element={<AccountProfile />} />
            </Route>

            <Route element={<ProtectedRoute allowedRoles={["admin"]} />}>
                <Route path="/tickets" element={<ServiceTickets />} />
                <Route path="/tickets/:id" element={<TicketDetails />} />
                <Route path="/technical/panel" element={<TechnicianPanel />}/>
            </Route>


        </Routes>
    );
}