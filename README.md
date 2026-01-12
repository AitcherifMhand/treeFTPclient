# FTP-TREE


## What's Done:

- Basic FTP client (client.java):
- Connects to FTP server
- Logs in with username/password
- Enters passive mode (PASV command)
- Reads server responses 

## How to Test:

```bash
``
pip install pyftpdlib
python testserver.py
javac client.java
java client 127.0.0.1 2453
java client 127.0.0.1 2453 user 12345
``