# OSI Model Layers in the Lean Clojure Stack

Primary-source mapping of the 7 OSI layers ([ISO/IEC 7498-1 / ITU-T X.200](https://www.itu.int/rec/T-REC-X.200)) onto the Lean Clojure stack: Babashka (`bb v1.13.223`), JVM Clojure, and standard JDK primitives.

> **Note:** No `CONTEXT.md` or `docs/adr/*` existed in this repository; this note is placed at `docs/research/osi-layers-lean-clojure.md`.

## Layer Summary

| OSI Layer           | Primary Owner            | JVM Clojure Primitives                                                                                            | Babashka (`bb v1.13.223`) Built-ins                                                        |
|:--------------------|:-------------------------|:------------------------------------------------------------------------------------------------------------------|:-------------------------------------------------------------------------------------------|
| **1. Physical**     | Hardware / NIC / Kernel  | None (OS-opaque)                                                                                                  | None (OS-opaque)                                                                           |
| **2. Data Link**    | OS Kernel / NIC Driver   | `java.net.NetworkInterface` (MAC metadata only)                                                                   | Not in default SCI allowlist (`Class/forName` loads it; `resolve` returns `nil`)           |
| **3. Network**      | OS Kernel (IPv4/IPv6)    | `java.net.InetAddress`, `Inet4Address`, `Inet6Address`                                                            | Same (`InetAddress`, `Inet4Address`, `Inet6Address` resolve)                               |
| **4. Transport**    | OS Kernel + JDK I/O      | `java.net.Socket`, `ServerSocket`, `DatagramSocket`; `java.nio.channels.SocketChannel`, `Selector`                | Same (`DatagramChannel` is excluded from default SCI allowlist); `org.httpkit` NIO loop    |
| **5. Session**      | JDK TLS + HTTP/Ring      | `javax.net.ssl.SSLSession`, `SSLSocket`, `SSLEngine`; `java.net.http.HttpClient`; `ring.middleware.session`       | `SSLSession`, `SSLSocket`, `SSLContext`, `java.net.http.HttpClient` (`SSLEngine` excluded) |
| **6. Presentation** | JDK + Data Codecs        | `StandardCharsets`, `GZIPInputStream`/`GZIPOutputStream`, `clojure.edn`, `clojure.data.json`, `cognitect.transit` | `StandardCharsets`, `GZIP*Stream`, `clojure.edn`, `cheshire.core`, `cognitect.transit`     |
| **7. Application**  | HTTP / Ring / DB Drivers | `java.net.http.HttpClient`, `org.httpkit`, Ring `SPEC.md`, `next.jdbc` + PG/SQLite JDBC                           | `babashka.http-client`, `org.httpkit.{client,server}`, `babashka.pods` (PG/SQLite pods)    |

---

## Layer-by-Layer Breakdown

### 1. Physical Layer
- **Spec:** Transmits raw unstructured bits across physical media (ISO/IEC 7498-1 / ITU-T X.200).
- **Lean Clojure boundary:** Neither JVM Clojure nor Babashka accesses physical signaling directly; the OS kernel and NIC firmware own this layer.

### 2. Data Link Layer
- **Spec:** Transfers frames node-to-node, handles MAC addressing and link-level error detection (ISO/IEC 7498-1 / ITU-T X.200).
- **JVM Clojure:** Does not expose raw Ethernet frames without native bindings (JNI/libpcap). Exposes local interface MAC metadata via `java.net.NetworkInterface#getHardwareAddress()` ([Oracle JDK 21 `NetworkInterface`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/NetworkInterface.html)).
- **Babashka (`bb v1.13.223`):** `java.net.NetworkInterface` is present in the native image (`Class/forName` succeeds) but omitted from SCI's default symbol allowlist (`(resolve 'java.net.NetworkInterface)` returns `nil`).

### 3. Network Layer
- **Spec:** Handles logical addressing, routing, and packet forwarding across networks (ISO/IEC 7498-1 / ITU-T X.200).
- **JVM & Babashka:** OS kernel owns IP routing tables and packet forwarding. Clojure code interacts with IPv4/IPv6 addresses via `java.net.InetAddress`, `java.net.Inet4Address`, and `java.net.Inet6Address` ([Oracle JDK 21 `InetAddress`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/InetAddress.html)). All three resolve directly in `bb v1.13.223`.

### 4. Transport Layer
- **Spec:** Provides end-to-end delivery, flow control, and port multiplexing over TCP and UDP (ISO/IEC 7498-1 / ITU-T X.200).
- **Blocking I/O (JVM & `bb`):**
  - TCP: `java.net.Socket` and `java.net.ServerSocket`.
  - UDP: `java.net.DatagramSocket` and `java.net.DatagramPacket`.
- **Non-blocking I/O (JVM & `bb`):**
  - `java.nio.channels.SocketChannel`, `java.nio.channels.ServerSocketChannel`, and `java.nio.channels.Selector` resolve in `bb v1.13.223`.
  - `java.nio.channels.DatagramChannel` is present via `Class/forName` but excluded from `bb`'s default SCI allowlist.
- **Lean event-driven server/client:** `http-kit` (`org.httpkit.server` and `org.httpkit.client`, built into `bb`) implements an event-driven loop directly over `java.nio.channels.Selector` and `SocketChannel` (`OP_CONNECT`, `OP_READ`, `OP_WRITE`) without Netty ([`http-kit/http-kit`](https://github.com/http-kit/http-kit)).

### 5. Session Layer
- **Spec:** Establishes, maintains, synchronizes, and terminates dialogues between applications (ISO/IEC 7498-1 / ITU-T X.200).
- **TLS session state:** `javax.net.ssl.SSLContext`, `javax.net.ssl.SSLSocket`, and `javax.net.ssl.SSLSession` manage TLS handshake and session resumption; all three resolve in `bb v1.13.223`. `javax.net.ssl.SSLEngine` is excluded from `bb`'s default SCI allowlist.
- **HTTP connection persistence:** `java.net.http.HttpClient` (JDK 11+, wrapped by `babashka.http-client`) and `org.httpkit.client` manage HTTP keep-alive connections and connection pools ([Babashka Book](https://book.babashka.org)).
- **Application session state:** On JVM Clojure HTTP servers, `ring.middleware.session` maintains stateful dialogues across stateless HTTP requests using cookies or server-side stores ([`ring-clojure/ring`](https://github.com/ring-clojure/ring)).

### 6. Presentation Layer
- **Spec:** Translates, encodes, compresses, and encrypts data for application consumption (ISO/IEC 7498-1 / ITU-T X.200).
- **Character encoding & compression (JVM & `bb`):**
  - `java.nio.charset.StandardCharsets` (e.g., `UTF_8`).
  - `java.util.zip.GZIPInputStream` and `java.util.zip.GZIPOutputStream`.
- **Encryption:** TLS record encryption via `javax.net.ssl`.
- **Wire formats:**
  - **EDN:** `clojure.edn/read-string` implements the data-only EDN specification ([`edn-format/edn`](https://github.com/edn-format/edn)); built into both JVM Clojure and `bb`.
  - **JSON:** `cheshire.core` is built into `bb v1.13.223`; `clojure.data.json` is an external contrib library on JVM Clojure and is absent from `bb`.
  - **Transit:** `cognitect.transit` is built into `bb v1.13.223` and available on JVM Clojure for typed Clojure values over JSON/MessagePack.

### 7. Application Layer
- **Spec:** Interfaces directly with software applications and end-user network protocols (ISO/IEC 7498-1 / ITU-T X.200).
- **HTTP / WebSocket clients & servers:**
  - `babashka.http-client` wraps `java.net.http.HttpClient` ([Babashka Book](https://book.babashka.org)).
  - `org.httpkit.client` and `org.httpkit.server` provide HTTP/1.1 and WebSocket support out of the box in `bb` and as a single-dependency library on JVM Clojure.
- **Ring HTTP abstraction:** The Ring specification ([`ring-clojure/ring` `SPEC.md`](https://github.com/ring-clojure/ring/blob/master/SPEC.md)) projects lower OSI metadata alongside Layer 7 fields in one immutable Clojure map:
  - Layer 3: `:remote-addr` (client IP string)
  - Layer 4: `:server-port` (TCP port integer)
  - Layer 5/6/7: `:scheme` (`:http`, `:https`, `:ws`, `:wss`) and `:protocol` (e.g., `"HTTP/1.1"`)
  - Layer 7: `:request-method`, `:uri`, `:query-string`, `:headers`, `:body` (`InputStream`)
- **Database protocols:**
  - **PostgreSQL:** Speaks the PostgreSQL wire protocol over TCP (Layer 4/7) via `next.jdbc` + `org.postgresql/postgresql` on JVM Clojure, or `babashka.pods` (`pod-babashka-postgresql`) in `bb`.
  - **SQLite:** Runs in-process against local files or memory via `org.xerial/sqlite-jdbc` (JVM) or `pod-babashka-go-sqlite3` (`bb`), bypassing Layers 1–4.
