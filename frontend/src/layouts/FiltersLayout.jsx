import { ListFilter } from "lucide-react";

import "../styles/pages/Filters.css";

export default function FiltersLayout({ children, onReset }) {
    return (
        <div className="filters-layout">

            <div className="filters-header">
                <div className="filters-title">
                    <ListFilter size={18} />
                    <h3>Filtry</h3>
                </div>

                <button
                    type="button"
                    className="filters-reset"
                    onClick={onReset}
                >
                    Wyczyść filtry
                </button>
            </div>

            <div className="filters-fields">
                {children}
            </div>

        </div>
    );
}