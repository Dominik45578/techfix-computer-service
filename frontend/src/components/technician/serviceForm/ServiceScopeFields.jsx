import { Plus, Trash2 } from "lucide-react";

import Input from "../../common/Input.jsx";
import Button from "../../common/Button.jsx";

export default function ServiceScopeFields({scope = [], onChange}) {
    function handleItemChange(index, value) {
        onChange(
            scope.map((item, i) =>
                i === index ? value : item
            )
        );
    }

    function handleAddItem() {
        onChange([...scope, ""]);
    }

    function handleRemoveItem(index) {
        onChange(
            scope.filter((_, i) => i !== index)
        );
    }

    return (
        <div className="service-form-field">
            <label>Zakres usługi</label>

            <div className="service-scope-list">
                {scope.map((item, index) => (
                    <div
                        className="service-scope-row"
                        key={index}
                    >
                        <div className="service-scope-input">
                            <Input
                                name={`scope-${index}`}
                                value={item}
                                placeholder={`Element zakresu ${index + 1}`}
                                onChange={event =>
                                    handleItemChange(
                                        index,
                                        event.target.value
                                    )
                                }
                            />
                        </div>

                        <button
                            type="button"
                            className="service-scope-remove"
                            onClick={() => handleRemoveItem(index)}
                            aria-label={`Usuń element ${index + 1}`}
                        >
                            <Trash2 size={18} />
                        </button>
                    </div>
                ))}
            </div>

            <div className="service-scope-add">
                <Button
                    text="Dodaj element zakresu"
                    icon={Plus}
                    variant="outline"
                    onClick={handleAddItem}
                />
            </div>
        </div>
    );
}