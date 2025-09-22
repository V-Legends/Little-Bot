import pandas as pd
import glob

#loads all Tship.csv files in the current directory
csv_files = glob.glob("T_ship*.csv")

dfs = [pd.read_csv(file) for file in csv_files]
combined_df = pd.concat(dfs, ignore_index=True)

#saves as one master file
combined_df.to_csv("combined_T_data.csv", index=False)
print("Combined", len(csv_files), "files into combined_T_data.csv")
