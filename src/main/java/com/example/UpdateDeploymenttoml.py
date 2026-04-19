
import toml
import configparser

# --- Load .properties file ---
config = configparser.ConfigParser()
config.read("config.properties")

# Access properties (configparser requires a section header)
# If your .properties has no [section], add a dummy one:
with open("config.properties", "r") as f:
    props_content = "[DEFAULT]\n" + f.read()

config.read_string(props_content)
props = dict(config["DEFAULT"])

# --- Load deployment.toml ---
with open("deployment.toml", "r") as f:
    deployment = toml.load(f)

# --- Update values ---
# Map property keys to TOML paths
# Example: props["db_url"] → deployment["database"]["url"]
if "db_url" in props:
    deployment.setdefault("database", {})["url"] = props["db_url"]

if "server_port" in props:
    deployment.setdefault("server", {})["port"] = int(props["server_port"])

if "app_name" in props:
    deployment["app_name"] = props["app_name"]

# --- Write back to deployment.toml ---
with open("deployment.toml", "w") as f:
    toml.dump(deployment, f)

print("deployment.toml updated successfully!")