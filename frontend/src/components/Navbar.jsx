import { useState, useEffect } from "react";
import {
    useNavigate,
    useLocation,
    Link,
    NavLink
} from "react-router-dom";

import { useAuth } from "../context/AuthContext.jsx";
import { CircleUserRound } from "lucide-react";
import Button from "./common/Button.jsx";

import "../styles/components/Navbar.css";
import logoImage from "../assets/images/logo.png";

export default function Navbar() {
    const navigate = useNavigate();
    const location = useLocation();

    const { initializing, isLoggedIn, isAdmin } = useAuth();

    const [menuOpen, setMenuOpen] = useState(false);

    function handleNavigate(path) {
        navigate(path);
        setMenuOpen(false);
    }

    function scrollToSection(sectionId) {
        setMenuOpen(false);

        if (
            location.pathname === "/" &&
            location.hash === `#${sectionId}`
        ) {
            document.getElementById(sectionId)?.scrollIntoView({
                behavior: "smooth",
                block: "start"
            });
        } else {
            navigate(`/#${sectionId}`);
        }
    }

    function isSectionActive(sectionId) {
        if (sectionId === "services" &&
            location.pathname.startsWith("/services/")) {
            return true;
        }

        if (location.pathname !== "/") {
            return false;
        }

        const currentSection = location.hash.slice(1) || "home";

        return currentSection === sectionId;
    }

    function getSectionClass(sectionId) {
        return `nav-link ${isSectionActive(sectionId) ? "active" : ""}`;
    }

    useEffect(() => {
        if (location.pathname !== "/" || !location.hash) return;

        const sectionId = location.hash.slice(1);

        document.getElementById(sectionId)?.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }, [location.pathname, location.hash]);

    return (
        <header className="navbar">

            <Link
                to="/"
                className="navbar-brand"
                onClick={() => setMenuOpen(false)}
            >
                <img
                    src={logoImage}
                    alt="TechFix Logo"
                    className="brand-logo-img"
                />
            </Link>

            <button
                type="button"
                className="navbar-toggle"
                aria-label={menuOpen ? "Zamknij menu" : "Otwórz menu"}
                aria-expanded={menuOpen}
                aria-controls="navbar-menu"
                onClick={() => setMenuOpen(prev => !prev)}
            >
                <span />
                <span />
                <span />
            </button>

            <nav
                id="navbar-menu"
                className={`navbar-nav ${menuOpen ? "navbar-nav-open" : ""}`}
            >

                <Link
                    to="/#home"
                    className={getSectionClass("home")}
                    onClick={event => {
                        event.preventDefault();
                        scrollToSection("home");
                    }}
                >
                    Strona główna
                </Link>

                <Link
                    to="/#services"
                    className={getSectionClass("services")}
                    onClick={event => {
                        event.preventDefault();
                        scrollToSection("services");
                    }}
                >
                    Usługi
                </Link>

                <Link
                    to="/#contact"
                    className={getSectionClass("contact")}
                    onClick={event => {
                        event.preventDefault();
                        scrollToSection("contact");
                    }}
                >
                    Kontakt
                </Link>

                {isAdmin && (
                    <>
                        <NavLink
                            to="/tickets"
                            className="nav-link"
                            onClick={() => setMenuOpen(false)}
                        >
                            Zgłoszenia
                        </NavLink>

                        <NavLink
                            to="/technical/panel"
                            className="nav-link"
                            onClick={() => setMenuOpen(false)}
                        >
                            Panel Serwisanta
                        </NavLink>
                    </>
                )}

                <div className="navbar-actions">
                    {initializing ? null : isLoggedIn ? (
                        <NavLink
                            to="/account"
                            className="navbar-account"
                            aria-label="Moje konto"
                            onClick={() => setMenuOpen(false)}
                        >
                            <CircleUserRound size={28} />
                        </NavLink>
                    ) : (
                        <>
                            <Button
                                text="Zaloguj się"
                                variant="outline"
                                onClick={() => handleNavigate("/login")}
                            />

                            <Button
                                text="Zarejestruj się"
                                variant="primary"
                                onClick={() => handleNavigate("/register")}
                            />
                        </>
                    )}
                </div>

            </nav>
        </header>
    );
}