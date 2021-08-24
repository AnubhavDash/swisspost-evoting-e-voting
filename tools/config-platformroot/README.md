# Config Platform Root Tool

The Config Platform root tool generates the root certificate authority (CA),
the system keys (encrypt certain data items in the Secure Data Manager before 
sending them to the voting server), and the control component keys and certificates.
The key material can be used for a certain period of time (usually one to two years);
one does not have to regenerate it for every election event.

## Usage

The config-platformroot is a standalone tool executed via a command-line interface.

## Development

```bash
mvn clean install
```
