import pandas as pd
import matplotlib.pyplot as plt
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_squared_error

#load your data
df = pd.read_csv("utility_data.csv")

#input features and target
X = df[["bot_x", "bot_y", "rat_x", "rat_y"]]
y = df["T"]

#split into train/test
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

#train the model
model = RandomForestRegressor(n_estimators=100, random_state=42)
model.fit(X_train, y_train)

#evaluate on test set
y_pred = model.predict(X_test)
mse = mean_squared_error(y_test, y_pred)
print(f"Test MSE: {mse:.4f}")

#learning curve
train_sizes = [0.1, 0.3, 0.5, 0.7, 1.0]
errors = []

for size in train_sizes:
    n = int(size * len(X_train))
    model.fit(X_train[:n], y_train[:n])
    pred = model.predict(X_test)
    errors.append(mean_squared_error(y_test, pred))

#plot learning curve
plt.plot(train_sizes, errors, marker='o')
plt.xlabel("Training Set Size")
plt.ylabel("MSE on Test Set")
plt.title("Learning Curve")
plt.grid(True)
plt.savefig("learning_curve.png")
plt.show()
