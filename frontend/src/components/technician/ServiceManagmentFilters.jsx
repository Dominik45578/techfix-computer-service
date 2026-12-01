import Select from "../common/Select.jsx";
import FiltersLayout from "../../layouts/FiltersLayout.jsx";

const statusOptions = [
    { value: "all", label: "Wszystkie statusy" },
    { value: "active", label: "Aktywne" },
    { value: "inactive", label: "Nieaktywne" }
];

const sortOptions = [
    { value: "name_asc", label: "Nazwa A–Z" },
    { value: "name_desc", label: "Nazwa Z–A" },
    { value: "newest", label: "Od najnowszych" },
    { value: "oldest", label: "Od najstarszych" }
];

export default function ServiceManagementFilters({filters, categories = [], onChange, onReset}) {
    const categoryOptions = [
        { value: "all", label: "Wszystkie kategorie" },
        ...categories.map(category => ({
            value: category,
            label: category
        }))
    ];

    return (
        <FiltersLayout onReset={onReset}>

            <div className="filter-field">
                <label htmlFor="filter-search">
                    Wyszukaj usługę
                </label>

                <input
                    id="filter-search"
                    type="text"
                    placeholder="Nazwa usługi..."
                    value={filters.search}
                    onChange={event =>
                        onChange("search", event.target.value)
                    }
                />
            </div>

            <Select
                id="filter-category"
                label="Kategoria"
                value={filters.category}
                options={categoryOptions}
                onChange={event =>
                    onChange("category", event.target.value)
                }
            />

            <Select
                id="filter-status"
                label="Status"
                value={filters.status}
                options={statusOptions}
                onChange={event =>
                    onChange("status", event.target.value)
                }
            />

            <Select
                id="filter-sort"
                label="Sortowanie"
                value={filters.sort}
                options={sortOptions}
                onChange={event =>
                    onChange("sort", event.target.value)
                }
            />

        </FiltersLayout>
    );
}