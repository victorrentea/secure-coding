# Python twin of SymmetricEncryption.java: AES/CBC/PKCS5Padding, same steps, same printouts.
# Needs: pip install cryptography
import base64
import secrets

from cryptography.hazmat.primitives import padding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes


def print_text(name: str, data: bytes) -> None:
    print(f"{name}: {data.decode()}")
    print(f"{name}length: {len(data)} bytes = {len(data) * 8} bits.")
    print("\r\n")


def print_byte_array(name: str, data: bytes) -> None:
    print(f"{name} base64: {base64.b64encode(data).decode()}")
    print(f"{name} length: {len(data)} bytes = {len(data) * 8} bits.")
    print()


def generate_random_bytes(count: int) -> bytes:
    return secrets.token_bytes(count)  # cryptographically secure, like SecureRandom


def generate_iv() -> bytes:
    return generate_random_bytes(16)  # AES block size = 128 bits


def parse_symmetric_key_from_base64(key_base64: str) -> bytes:
    return base64.b64decode(key_base64)


def generate_symmetric_key() -> bytes:
    return generate_random_bytes(192 // 8)  # 192 bits: allowed for AES


def test_symmetric_encryption() -> None:
    # key = generate_symmetric_key()
    key = parse_symmetric_key_from_base64("PAfo78wex8ncPKeixDT3NAcFO/5orNKO")
    print_byte_array("key", key)

    # === get a random Initialization Vector (IV) aka "nonce" = number-used-once
    nonce = generate_iv()
    print_byte_array("nonce", nonce)

    input = "role=user;ssn=123-45-6789".encode()
    print_text("input", input)

    # === encrypt using key + nonce  (PKCS5Padding in Java = PKCS7 with 128-bit blocks)
    padder = padding.PKCS7(algorithms.AES.block_size).padder()
    padded = padder.update(input) + padder.finalize()
    encryptor = Cipher(algorithms.AES(key), modes.CBC(nonce)).encryptor()
    encrypted_output = encryptor.update(padded) + encryptor.finalize()
    print_byte_array("encrypted output", encrypted_output)

    # === in transit: the nonce travels in clear, next to the encrypted data (only the key stays secret)
    in_transit = nonce + encrypted_output
    print(f"in transit: {base64.b64encode(in_transit).decode()}  = nonce ({len(nonce)} bytes) + encrypted data ({len(encrypted_output)} bytes)")
    print()

    # === man-in-the-middle (ISP, rogue wifi...): sees ONLY what is in transit. No key, no plaintext.
    # He only knows the message FORMAT: every message starts with "role=user". He flips bits in the nonce
    # so that the receiver reads "role=root". CBC has NO integrity check -> nobody notices.
    known_prefix, wanted_prefix = b"role=user", b"role=root"  # same length; the ssn stays unknown to him
    tampered = bytearray(in_transit)
    for i in range(len(known_prefix)):
        tampered[i] ^= known_prefix[i] ^ wanted_prefix[i]  # 1st block plaintext = decrypt(block) XOR nonce
    tampered = bytes(tampered)
    print(f"tampered:   {base64.b64encode(tampered).decode()}  <- man-in-the-middle changed only the nonce")
    print()

    # === the receiver splits what arrived back into nonce + encrypted data
    received_nonce, received_encrypted = tampered[:16], tampered[16:]

    # === decrypt using key + nonce
    decryptor = Cipher(algorithms.AES(key), modes.CBC(received_nonce)).decryptor()
    decrypted_padded = decryptor.update(received_encrypted) + decryptor.finalize()
    unpadder = padding.PKCS7(algorithms.AES.block_size).unpadder()
    decrypted_output = unpadder.update(decrypted_padded) + unpadder.finalize()
    print_text("decrypted input", decrypted_output)

    print(f"no error, the receiver cannot tell: sent {input!r}, received {decrypted_output!r}")
    # FIX: AES/GCM (authenticated encryption) -> decryption fails with InvalidTag if anything was changed in transit


if __name__ == "__main__":
    test_symmetric_encryption()
