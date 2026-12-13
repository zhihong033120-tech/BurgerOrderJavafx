import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BurgerOrderApp extends Application {
    static class Ingredient {
        private String name;
        private double price;
        private int calories;
        private String category;
        private boolean required;

        Ingredient(String name, double price, int calories, String category, boolean required) {
            this.name = name;
            this.price = price;
            this.calories = calories;
            this.category = category;
            this.required = required;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public int getCalories() {
            return calories;
        }

        public String getCategory() {
            return category;
        }

        public boolean isRequired() {
            return required;
        }

        @Override
        public String toString() {
            String text = name + " [" + category + "] - RM " + price + " (" + calories + " kcal)";
            if (required) {
                text = text + " [Required]";
            }
            return text;
        }
    }

    static class Burger {
        private String name;
        private Ingredient[] ingredients = new Ingredient[20];
        private int count = 0;

        Burger(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public int getCount() {
            return count;
        }

        public Ingredient getIngredientAt(int index) {
            if (index >= 0 && index < count) {
                return ingredients[index];
            }
            return null;
        }

        boolean hasIngredient(Ingredient ing) {
            for (int i = 0; i < count; i++) {
                if (ingredients[i].getName().equals(ing.getName())) {
                    return true;
                }
            }
            return false;
        }

        boolean addIngredient(Ingredient ing) {
            if (hasIngredient(ing)) {
                return false;
            }
            if (count >= ingredients.length) {
                return false;
            }
            ingredients[count] = ing;
            count = count + 1;
            return true;
        }

        boolean removeIngredient(Ingredient ing) {
            if (ing.isRequired()) {
                return false;
            }
            for (int i = 0; i < count; i++) {
                if (ingredients[i].getName().equals(ing.getName())) {
                    // ???????????,????
                    for (int j = i; j < count - 1; j++) {
                        ingredients[j] = ingredients[j + 1];
                    }
                    ingredients[count - 1] = null;
                    count = count - 1;
                    return true;
                }
            }
            return false;
        }

        double totalPrice() {
            double sum = 0;
            for (int i = 0; i < count; i++) {
                sum = sum + ingredients[i].getPrice();
            }
            return Math.round(sum * 100.0) / 100.0;
        }

        int totalCalories() {
            int sum = 0;
            for (int i = 0; i < count; i++) {
                sum = sum + ingredients[i].getCalories();
            }
            return sum;
        }

        String getDetails() {
            String s = "Burger: " + name + "\n";
            for (int i = 0; i < count; i++) {
                s = s + "- " + ingredients[i].getName() + " (" + ingredients[i].getCategory() + ")";
                if (ingredients[i].isRequired()) {
                    s = s + " (Required)";
                }
                s = s + " : RM " + ingredients[i].getPrice() + ", " + ingredients[i].getCalories() + " kcal\n";
            }
            return s;
        }
    }

    Burger currentBurger;
    ComboBox<String> burgerBox = new ComboBox<>();
    ListView<Ingredient> currentList = new ListView<>();
    ListView<Ingredient> extraList = new ListView<>();
    TextField qtyField = new TextField("1");
    Label msgLabel = new Label("Please select a burger.");
    TextArea summaryArea = new TextArea();

    @Override
    public void start(Stage stage) {
        burgerBox.getItems().addAll("Beef Burger", "Chicken Burger", "Fish Burger");
        currentList.setPrefHeight(130);
        extraList.setPrefHeight(130);
        extraList.getItems().addAll(
                new Ingredient("Cheese", 1.50, 110, "Dairy", false),
                new Ingredient("Lettuce", 0.80, 10, "Vegetable", false),
                new Ingredient("Tomato", 0.80, 15, "Vegetable", false),
                new Ingredient("Bacon", 2.50, 140, "Meat", false),
                new Ingredient("Egg", 1.80, 90, "Protein", false)
        );

        qtyField.setPrefWidth(50);
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(130);

        Button addBtn = new Button("Add");
        Button removeBtn = new Button("Remove");
        Button calcBtn = new Button("Calculate");
        Button clearBtn = new Button("Clear");

        burgerBox.setOnAction(e -> {
            if (burgerBox.getValue() != null) {
                currentBurger = makeBurger(burgerBox.getValue());
                refreshList();
                summaryArea.clear();
                msgLabel.setText("Selected " + currentBurger.getName());
            }
        });

        addBtn.setOnAction(e -> {
            if (currentBurger == null) {
                msgLabel.setText("Select a burger first.");
                return;
            }
            Ingredient item = extraList.getSelectionModel().getSelectedItem();
            if (item == null) {
                msgLabel.setText("Select an extra ingredient first.");
                return;
            }
            if (currentBurger.addIngredient(item)) {
                refreshList();
                msgLabel.setText("Added " + item.getName());
            } else {
                msgLabel.setText(item.getName() + " cannot be added (already added or full).");
            }
        });

        removeBtn.setOnAction(e -> {
            if (currentBurger == null) {
                msgLabel.setText("Select a burger first.");
                return;
            }
            Ingredient item = currentList.getSelectionModel().getSelectedItem();
            if (item == null) {
                msgLabel.setText("Select an ingredient to remove.");
                return;
            }
            if (item.isRequired()) {
                msgLabel.setText("Cannot remove required ingredient: " + item.getName());
                return;
            }
            currentBurger.removeIngredient(item);
            refreshList();
            msgLabel.setText("Removed " + item.getName());
        });

        calcBtn.setOnAction(e -> {
            if (currentBurger == null) {
                msgLabel.setText("Select a burger first.");
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(qtyField.getText().trim());
            } catch (Exception ex) {
                msgLabel.setText("Please enter a number (1 - 5).");
                return;
            }
            if (qty < 1 || qty > 5) {
                msgLabel.setText("Quantity must be between 1 and 5.");
                return;
            }

            double price = Math.round(currentBurger.totalPrice() * qty * 100.0) / 100.0;
            int cal = currentBurger.totalCalories() * qty;
            summaryArea.setText(currentBurger.getDetails()
                    + "------------------\n"
                    + "Quantity: " + qty + "\n"
                    + "Total Price: RM " + price + "\n"
                    + "Total Calories: " + cal + " kcal");
            msgLabel.setText("Order calculated.");
        });

        clearBtn.setOnAction(e -> {
            currentBurger = null;
            burgerBox.setValue(null);
            currentList.getItems().clear();
            qtyField.setText("1");
            summaryArea.clear();
            msgLabel.setText("Cleared.");
        });

        VBox root = new VBox(8,
                new HBox(10, new Label("Burger:"), burgerBox),
                new Label("Current Ingredients:"), currentList,
                new Label("Available Ingredients:"), extraList,
                new HBox(10, addBtn, removeBtn),
                new HBox(10, new Label("Qty (1-5):"), qtyField, calcBtn, clearBtn),
                msgLabel,
                summaryArea
        );
        root.setPadding(new Insets(12));

        stage.setTitle("Burger Order Station");
        stage.setScene(new Scene(root, 480, 600));
        stage.show();
    }

    Burger makeBurger(String type) {
        Burger b = new Burger(type);
        b.addIngredient(new Ingredient("Bun", 2.00, 150, "Bread", true));
        if (type.equals("Beef Burger")) {
            b.addIngredient(new Ingredient("Beef Patty", 6.50, 290, "Meat", true));
            b.addIngredient(new Ingredient("Cheese", 1.50, 110, "Dairy", false));
        } else if (type.equals("Chicken Burger")) {
            b.addIngredient(new Ingredient("Chicken Patty", 5.50, 220, "Meat", true));
            b.addIngredient(new Ingredient("Lettuce", 0.80, 10, "Vegetable", false));
        } else {
            b.addIngredient(new Ingredient("Fish Patty", 6.00, 250, "Seafood", true));
            b.addIngredient(new Ingredient("Tomato", 0.80, 15, "Vegetable", false));
        }
        return b;
    }

    void refreshList() {
        currentList.getItems().clear();
        if (currentBurger != null) {
            for (int i = 0; i < currentBurger.getCount(); i++) {
                currentList.getItems().add(currentBurger.getIngredientAt(i));
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}