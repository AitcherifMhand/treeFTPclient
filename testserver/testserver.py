import os
import logging
from pyftpdlib.authorizers import DummyAuthorizer
from pyftpdlib.handlers import FTPHandler
from pyftpdlib.servers import FTPServer

# Enable logging to see what's happening
logging.basicConfig(level=logging.DEBUG)

def run_server():
    authorizer = DummyAuthorizer()
    authorizer.add_user("user", "12345", ".", perm="elradfmwMT")
    authorizer.add_anonymous(os.getcwd())
    
    handler = FTPHandler
    handler.authorizer = authorizer
    handler.permit_foreign_addresses = True
    
    address = ("127.0.0.1", 2453)
    server = FTPServer(address, handler)
    server.max_cons = 256
    server.max_cons_per_ip = 5
    print(f"Starting FTP server on {address[0]}:{address[1]}...")
    print("User credentials: user / 12345")
    print("Anonymous access enabled")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nServer shutting down...")
        server.close_all()

if __name__ == "__main__":
    run_server()