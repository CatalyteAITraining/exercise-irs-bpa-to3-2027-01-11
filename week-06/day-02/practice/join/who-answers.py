#!/usr/bin/env python3
"""Reads parcels.yaml and follows a request:  python3 who-answers.py
Supplied; you don't change it. It only reads the file. No platform is asked."""
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.dont_write_bytecode = True
sys.path.insert(0, str(HERE.parent / "pipeline/tools"))
import miniyaml  # noqa: E402

try: objects = {o["kind"]: o for o in miniyaml.load_all((HERE / "parcels.yaml").read_text()) if o}
except miniyaml.YamlError as e: sys.exit(f"parcels.yaml is not read as YAML: {e}")
route, service, deployment = objects["Route"]["spec"], objects["Service"], objects["Deployment"]["spec"]
port = next((p for p in service["spec"]["ports"] if p["name"] == route["port"]["targetPort"]), None)
if route["to"]["name"] != service["metadata"]["name"] or not port:
    sys.exit("The Route names a Service or a port that is not in the file. Nobody answers.")
print(f"Route    -> Service {route['to']['name']}, port {port['name']}")
wanted, labels = service["spec"]["selector"], deployment["template"]["metadata"]["labels"]
text = ", ".join(f"{k}: {v}" for k, v in wanted.items())
found = deployment["replicas"] if wanted.items() <= labels.items() else 0
print(f"Service  -> copies with the label {text}: {found}")
if not found: sys.exit("No copy has that label. Nobody answers.")
inside = [p["containerPort"] for c in deployment["template"]["spec"]["containers"] for p in c["ports"]]
print(f"Copies   -> port {port['targetPort']} of the container. The program listens on {', '.join(map(str, inside))}")
if port["targetPort"] not in inside: sys.exit("Nothing listens on that port. Nobody answers.")
print("A request reaches the program.")
