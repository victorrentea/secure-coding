# Python twin of BCrypt.java.
# Needs: pip install bcrypt
import bcrypt

# bcrypt work factor - increase this when average CPU power of machines increases
STRENGTH = 10

# TO increase power, re-encode it at first user login (when you have the cleartext password); reset user's pass


def explore() -> None:
    encoded_password = bcrypt.hashpw(b"password", bcrypt.gensalt(rounds=STRENGTH))  # random salt, stored in the hash

    print("{bcrypt}" + encoded_password.decode())

    # TODO assert that bcrypt matches is true
    assert bcrypt.checkpw(b"password", encoded_password)

    # TODO assert that bcrypt matches is false
    assert not bcrypt.checkpw(b"different", encoded_password)


if __name__ == "__main__":
    explore()
