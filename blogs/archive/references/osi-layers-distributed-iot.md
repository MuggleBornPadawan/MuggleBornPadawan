# Why OSI Layers Matter in Distributed Parallel Compute Across Heterogeneous Form Factors

Primary-source analysis extending [osi-layers-lean-clojure.md](file:///home/rgroot/d/d/osi-layers-lean-clojure.md) from single-host JVM Clojure and Babashka (`bb v1.13.223`) to systems spanning constrained IoT nodes, BLE peripherals, mobile/smart devices, edge gateways, and multi-node parallel compute clusters.

> **Note:** No `CONTEXT.md` or `docs/adr/*` existed in `/home/rgroot/d/d`; this document is placed beside [osi-layers-lean-clojure.md](file:///home/rgroot/d/d/osi-layers-lean-clojure.md) at `/home/rgroot/d/d/osi-layers-distributed-iot.md`.

---

## 1. Core Reality: Why Strict Layering Breaks at Both Extremes

On homogeneous servers and desktops, the 7-layer OSI model ([ISO/IEC 7498-1 / ITU-T X.200](https://www.itu.int/rec/T-REC-X.200)) collapses cleanly into the 4-layer Internet host model of **IETF RFC 1122** (Link, Internet, Transport, Application), letting Lean Clojure code operate at Layers 5–7 while the OS kernel owns Layers 1–4.

**IETF RFC 3439** (*Some Internet Architectural Guidelines and Philosophy*, "Layering Considered Harmful") warns that treating conceptual layers as rigid implementation boundaries degrades performance and creates hidden inter-layer dependencies. When a distributed compute fabric spans microcontrollers, smart devices, and high-throughput compute nodes, OSI boundaries become explicit engineering constraints for two opposing reasons:

| Pressure Pole | Dominant Form Factors | OSI Distortion | Concrete Engineering Consequence |
|:--------------|:----------------------|:---------------|:---------------------------------|
| **Resource & Radio Compression** | Class 0/1/2 MCUs, BLE sensors, LoRaWAN, automotive/industrial buses | Layers omitted, compressed, or buffered across sleep cycles | 8–127 byte L2 frames cannot carry raw 40B IPv6 headers; radios sleep longer than TCP timeouts; BLE/CAN omit IP entirely. |
| **Throughput & Latency Bypass** | Multi-core servers, GPU/AI clusters, HPC nodes | OS kernel L2–L4 stack bypassed; L6 ser/deser eliminated | Kernel copies and interrupts bottleneck collectives; RoCEv2 offloads transport to NIC hardware and requires L2 lossless flow control. |

---

## 2. Device Form Factor Envelopes vs. Lean Clojure Footprint

**IETF RFC 7228** (*Terminology for Constrained-Node Networks*, Section 3) defines constrained device classes by data size (RAM) and code size (Flash). Comparing those limits against local runtime measurements shows exact architectural boundaries:

| Form Factor / Class | Memory & Code Envelope | Active OSI Layers | Typical Stack | Can Run `bb` / JVM Directly? |
|:--------------------|:-----------------------|:------------------|:--------------|:-----------------------------|
| **Class 0 Sensor / Industrial Bus** | `<< 10 KiB` RAM, `<< 100 KiB` Flash (RFC 7228) | L1–L2 (+ tiny app frame) | ISO 11898-1 CAN (8B) / CAN FD (64B), I2C, SPI | **No.** Requires proxy or edge gateway for IP. |
| **BLE Peripheral / Wearable** | MCU-class RAM/Flash | L1–L2 + ATT/GATT | BLE L2CAP channel `0x0004` (`ATT_MTU` 23B default, 20B payload; up to 517B) | **No.** Skips L3 IP and L4 TCP entirely unless IPSP is added. |
| **Class 1 Constrained IP Node** | `~10 KiB` RAM, `~100 KiB` Flash (RFC 7228) | L1–L2 + L2.5 + L3–L4 + L6–L7 | IEEE 802.15.4 + 6LoWPAN + RPL/IPv6 + UDP + DTLS/OSCORE + CBOR + CoAP | **No.** Too small for HTTP/TLS/JVM; speaks specialized IP stacks. |
| **Class 2 Constrained IP Node** | `~50 KiB` RAM, `~250 KiB` Flash (RFC 7228) | L1–L7 | Wi-Fi / Thread / Cellular IoT + TLS/DTLS + MQTT / CoAP / Matter | **No.** Supports standard IP protocols in C/Rust/RTOS, not JVM/`bb`. |
| **Smart Device / Mobile / SBC** | Hundreds of MiB to GiB RAM | Full L1–L7 | Linux/Android/iOS, Wi-Fi + 5G + BLE, HTTP/2–3, QUIC, Matter commissioner | **Yes (Linux SBC / Desktop).** Local `bb v1.13.223` binary is **86 MiB** and measures **64,960 KiB (~63.4 MiB) RSS** (`>1,200×` Class 2 RAM). |
| **Parallel Compute Worker / GPU Node** | Tens to hundreds of GiB RAM / VRAM | L1–L7 + Kernel Bypass | 100G–800G Ethernet / RoCEv2 (UDP 4791 + L2 PFC), Arrow Flight/gRPC, JVM/C++/CUDA | **Yes (Control, Orchestration, JVM Workers).** Native/C++/CUDA handles GPU RDMA; JVM/FFM bridges off-heap buffers. |

---

## 3. Layer-by-Layer Impact Across Form Factors & Parallel Compute

### Layers 1 & 2: Physical Media, Frame MTU Limits, and Lossless Fabrics

- **MTU and Payload Cliff:** **IETF RFC 8200** mandates a **1280-octet minimum MTU** for IPv6 links. Constrained L1/L2 links fall far below this threshold:
  - **Classical CAN / CAN FD (ISO 11898-1):** Data Link + Physical Coding Sublayer only; **8-byte** classical payload, **64-byte** CAN FD payload.
  - **Bluetooth Low Energy (Bluetooth Core Specification):** ATT/GATT runs directly over L2CAP fixed channel `0x0004` with a mandatory **23-octet default `ATT_MTU`** (**20 bytes** usable payload after the 3-byte ATT header), optionally negotiated up to 512-byte attribute values (517-byte `ATT_MTU` on common OS stacks).
  - **LoRaWAN (RFC 8376 / RFC 9011):** Application payload drops to **51 bytes** at Data Rate 0 (DR0), paired with tight regional duty-cycle and airtime limits.
  - **IEEE 802.15.4 (RFC 4944):** Maximum physical frame size is **127 bytes** (leaving ~81 bytes after MAC and AES-CCM-128 security headers).
- **Parallel Compute L2 Coupling:** High-speed Ethernet drops packets on congestion, triggering Go-Back-N stalls in RDMA transport. **RoCEv2** therefore relies on L2 **IEEE 802.1Qbb Priority Flow Control (PFC)** and **ECN/DCQCN** to keep the fabric near-lossless across leaf-spine topologies.
- **Lean Clojure Mapping ([osi-layers-lean-clojure.md](file:///home/rgroot/d/d/osi-layers-lean-clojure.md#L23-L30)):**
  - L1 is OS-opaque in both `bb` and JVM Clojure; L2 exposes only local interface metadata via `java.net.NetworkInterface` (which resolves to `nil` in `bb v1.13.223` default SCI allowlist).
  - Gateway nodes running `bb` bridge non-IP L1/L2 buses (CAN, BLE HCI, serial/RS-485, LoRaWAN concentrators) via OS device files or out-of-process **`babashka/pods`** (bencode framing + JSON/EDN/Transit payloads over `stdin`/`stdout`), while JVM Clojure uses JNI or **JDK 22 Foreign Function & Memory API (JEP 454, `MemorySegment`)**.

### Layer 2.5 (Adaptation) & Layer 3 (Network): Header Compression, Mesh Routing, and Roaming

- **6LoWPAN (RFC 4944 & RFC 6282):** Bridges the ~10× gap between IPv6 (1280B min MTU) and IEEE 802.15.4 (127B frame) via L2.5 fragmentation/reassembly and IPHC header compression—shrinking a **40-byte IPv6 header** down to as few as **2 bytes** and an **8-byte UDP header** down to **3–4 bytes**.
- **SCHC over LPWAN (RFC 8724 & RFC 9011):** Applies Static Context Header Compression and fragmentation so IPv6/UDP/CoAP packets fit inside 51-byte LoRaWAN DR0 payloads.
- **Lossy Mesh Routing (RFC 6550):** RPL builds Destination-Oriented Directed Acyclic Graphs (DODAGs) optimizing for link loss, latency, and energy rather than shortest hop count.
- **Unifying Heterogeneous Links via IPv6:** The **Connectivity Standards Alliance Matter** specification places **IPv6 (L3)** as a common waist over Ethernet (802.3), Wi-Fi (802.11), and Thread (802.15.4 via a Thread Border Router), while reserving BLE (L2) strictly for out-of-band device commissioning (or Wi-Fi Unsynchronized Service Discovery in Matter 1.4.2).
- **L3 Encapsulation for Parallel Compute Routing:** Original RoCEv1 (EtherType `0x8915`) was trapped in a single L2 broadcast domain; **RoCEv2 (IBTA Annex A17)** wraps InfiniBand transport headers inside **IPv4/IPv6 + UDP (port 4791)** specifically so L3 leaf-spine switches can route and ECMP-hash flows using dynamic UDP source ports.

### Layer 4 (Transport): TCP Fragility, QUIC Migration, and Kernel Bypass

- **Why TCP Breaks Across Mobile & Sleepy Edge Nodes:**
  - **4-tuple coupling:** TCP binds connection identity to `(src IP, src port, dst IP, dst port)`. When a phone, robot, or drone switches from Wi-Fi to 5G or hits NAT rebinding, the 4-tuple breaks and forces a new handshake.
  - **Head-of-line (HoL) blocking:** A single lost packet on a noisy wireless link stalls all multiplexed application messages on that TCP stream.
  - **Asymmetric sleep cycles (RFC 8376):** NB-IoT uses **eDRX** (paging sleep cycles up to **10.24 seconds** in RRC Connected mode and up to **3 hours** in RRC Idle mode) and **PSM** (deep sleep unreachable by downlink except in short post-uplink/TAU windows). Bidirectional TCP assumptions fail when devices sleep 99% of the time.
- **UDP Multiplexing & Migration (RFC 9000):** **QUIC** runs over UDP, replaces 4-tuple binding with an explicit **Connection ID (CID)** plus `PATH_CHALLENGE`/`PATH_RESPONSE` validation for seamless Wi-Fi↔5G migration, and multiplexes independent streams to eliminate transport-level HoL blocking.
- **Kernel Bypass (IBTA Annex A17):** Traditional OS kernel sockets (the L2–L4 boundary described in `osi-layers-lean-clojure.md`) incur syscalls, context switches, interrupts, and buffer copies. RoCEv2 RNICs execute RDMA verbs (`IBV_WR_SEND`, `IBV_WR_RDMA_WRITE`) directly against application/GPU memory (e.g., GPUDirect RDMA) for sub-microsecond latency at 100G–800G rates.
- **Lean Clojure Verification (`bb v1.13.223` & OpenJDK `25.0.5.1` LTS):**
  - **Non-blocking UDP gap in `bb`:** Confirmed locally that `(resolve 'java.nio.channels.DatagramChannel)` returns `nil` in `bb v1.13.223` (`Class/forName` succeeds), whereas `java.net.DatagramSocket` resolves. High-concurrency non-blocking UDP (CoAP servers, custom telemetry protocols) requires reflection, JVM Clojure, or pods.
  - **HTTP/3 / QUIC status in JDK:** Verified via `javap java.net.http.HttpClient$Version` that both `bb v1.13.223` and local **OpenJDK 25.0.5.1 LTS** expose only `[HTTP_1_1, HTTP_2]`. Native `HttpClient.Version.HTTP_3` arrived in **JDK 26 (JEP 517, GA March 2026)**—and JEP 517 explicitly keeps QUIC internal (no public QUIC transport API and no JDK server-side HTTP/3).
  - **High-concurrency TCP & blocking I/O:** `java.util.concurrent.Executors/newVirtualThreadPerTaskExecutor` (JDK 21 **JEP 444**) and `clojure.core.async` work natively in `bb v1.13.223`, complementing `http-kit`'s NIO `Selector` event loop.

### Layer 5 (Session): Decoupling Dialogue State from Link State

- **Brokered Session Persistence (OASIS MQTT v5.0):** Decouples L5 session state from L4 TCP lifetime by splitting MQTT 3.1.1's single `Clean Session` flag into **`Clean Start`** (`0` resumes prior session) and **`Session Expiry Interval`** (a 4-byte unsigned integer in seconds, up to `0xFFFFFFFF` for non-expiring sessions). Brokers hold subscriptions and QoS 1/2 queues while IoT devices sleep or roam.
- **Fast / Roaming Cryptographic Sessions:**
  - **TLS 1.3 (RFC 8446):** Pre-Shared Key (**PSK**) resumption and **0-RTT** data skip full asymmetric handshakes when sleepy devices wake.
  - **DTLS 1.2 Connection ID (RFC 9146):** Adds an explicit CID to the DTLS record header so constrained datagram sessions survive client IP/port changes across NATs and cellular handovers.
  - **Matter Sessions:** Separates **PASE** (Password-Authenticated Session Establishment during commissioning) from **CASE** (Certificate-Authenticated Session Establishment for operational traffic).
- **Parallel Compute Worker Leases:** TCP half-open sockets do not detect dead or partitioned compute workers quickly enough; distributed parallel coordinators enforce explicit L5/L7 heartbeats and lease expirations.
- **Lean Clojure Mapping:** `bb v1.13.223` exposes `SSLContext`, `SSLSocket`, `SSLSession`, and HTTP keep-alive pooling (`babashka.http-client`, `org.httpkit.client`), while omitting `javax.net.ssl.SSLEngine` from the default SCI allowlist—limiting zero-thread custom async TLS servers inside `bb` without JVM Clojure or reverse proxies.

### Layer 6 (Presentation): Serialization Cost, Endianness, Zero-Copy, and Object Security

- **Payload Size vs. Airtime & CPU:**
  - `clojure.edn` and JSON (`cheshire.core`) are ergonomic on JVM/`bb` control planes, but verbose ASCII encoding pushes constrained radios past 20–127B frame boundaries, triggering L2/L3 fragmentation and multiplicative packet loss.
  - **CBOR (RFC 8949)** delivers compact binary self-describing serialization with minimal code footprint for CoAP/Matter/COSE.
  - **`cognitect.transit`** (built into `bb v1.13.223` and JVM Clojure) preserves Clojure keywords, UUIDs, and tagged types over JSON or MessagePack for gateway-to-cluster hops.
- **Columnar Zero-Copy for Parallel Compute (Apache Arrow):** Standard row-oriented formats (JSON, EDN, Protobuf) burn CPU cycles marshaling large arrays between workers. **Apache Arrow IPC** fixes contiguous columnar memory layouts identically in-memory and on-the-wire across C++, Rust, Python, JVM, and GPU buffers, enabling zero-copy handoffs.
- **Cross-Architecture Endianness:** Distributed systems mix `LITTLE_ENDIAN` hosts (verified locally in `bb` via `ByteOrder/nativeOrder`) with network protocols and `java.nio.ByteBuffer` (verified locally: defaults to `BIG_ENDIAN`). Binary framing at L6 must set `.order` explicitly.
- **End-to-End Object Security Across Gateways (RFC 8613):** Hop-by-hop TLS/DTLS (L5/L6) terminates at edge proxies/border routers, exposing plaintext in gateway memory. **OSCORE** wraps CoAP payloads and sensitive options using **COSE/CBOR** at L6/L7 so an untrusted gateway (including a Lean Clojure CoAP-to-HTTP proxy) can translate transport/protocol headers without reading or tampering with payload data.

### Layer 7 (Application): Protocol Diversity and Gateway Translation

| Domain | Primary L7 Protocol | Transport / Framing | Role in Distributed Compute |
|:-------|:--------------------|:--------------------|:----------------------------|
| **Constrained IoT** | **CoAP (RFC 7252)** | UDP, **4-byte binary header** | RESTful state & Observe on Class 1/2 nodes; translates cleanly to HTTP at gateways. |
| **Telemetry Fan-In / Fan-Out** | **MQTT v5.0 (OASIS)** | TCP + persistent L5 sessions | Space/time decoupling between sleepy/mobile devices and parallel worker pools. |
| **Smart Home Control** | **Matter (CSA)** | UDP/MRP or TCP over IPv6 | Standardized Node/Endpoint/Cluster data model across Wi-Fi, Ethernet, and Thread. |
| **Parallel Data Planes** | **Apache Arrow Flight** | HTTP/2 + gRPC + Arrow IPC | Coordinator returns sharded `FlightInfo` endpoints + `Ticket` tokens so workers stream partitions in parallel, avoiding single-stream JDBC/REST bottlenecks. |
| **Web & Control Planes** | **HTTP/1.1, HTTP/2, HTTP/3 (RFC 9114)** | TCP or QUIC | API gateways, Ring (`SPEC.md`) handlers, cluster scheduling. |

- **Ring `SPEC.md` Leakage & Boundary:** As shown in [osi-layers-lean-clojure.md](file:///home/rgroot/d/d/osi-layers-lean-clojure.md#L68-L72), Ring projects L3 (`:remote-addr`), L4 (`:server-port`), and L5–L7 (`:scheme`, `:protocol`, `:headers`, `:body`) into a single Clojure map—assuming an HTTP-over-TCP dialogue. That abstraction fits edge API gateways and control planes, not raw UDP telemetry, BLE GATT characteristics, or RDMA tensor collectives.
- **Local vs. Cluster Persistence:** SQLite (`pod-babashka-go-sqlite3` / `sqlite-jdbc`, bypassing L1–L4) provides local store-and-forward buffering on edge gateways when upstream WAN links drop; PostgreSQL anchors cluster-wide state over TCP.

---

## 4. Architectural Placement Guide for Lean Clojure

| OSI Boundary | Owned By | Role in Multi-Form-Factor Parallel Compute |
|:-------------|:---------|:-------------------------------------------|
| **MCU / Radio Edge (L1–L4/L7)** | C / Rust / Zephyr firmware | Speaks raw BLE GATT, CAN, LoRaWAN SCHC, or 6LoWPAN/CoAP/OSCORE within Class 0–2 RAM limits. |
| **Edge Gateway / Translator (L2–L7)** | **`bb` (`v1.13.223`) or JVM Clojure** | Terminates local serial/BLE/CoAP/MQTT streams (via `pods` or FFM), buffers offline bursts in SQLite, batches/converts CBOR↔Transit/Arrow, and forwards over HTTP/2, MQTT, or gRPC. |
| **Cluster Orchestrator & Workers (L5–L7)** | **JVM Clojure + JEP 444/454** | Coordinates parallel compute shards using virtual threads, `core.async`, Ring/http-kit control planes, PostgreSQL, and Arrow Flight / off-heap `MemorySegment` interfaces to native CUDA/RDMA engines. |

---

## 5. Primary Sources & Empirical Checks

1. **Local Runtime Verification (2026-12-03):** `babashka v1.13.223` (`86 MiB` binary, `64,960 KiB` RSS via `ps -o rss=`), OpenJDK `25.0.5.1` LTS (`javap java.net.http.HttpClient$Version` → `[HTTP_1_1, HTTP_2]`), `ByteOrder/nativeOrder` (`LITTLE_ENDIAN`) vs `ByteBuffer/allocate` (`BIG_ENDIAN`), SCI allowlist checks (`DatagramChannel`, `NetworkInterface`, `SSLEngine`, `MemorySegment` → `nil`; `DatagramSocket`, `clojure.core.async`, `Executors/newVirtualThreadPerTaskExecutor` → active).
2. **Baseline Mapping:** [osi-layers-lean-clojure.md](file:///home/rgroot/d/d/osi-layers-lean-clojure.md) (local repository reference).
3. **OSI & Internet Architecture:** ISO/IEC 7498-1 / ITU-T X.200 ([itu.int](https://www.itu.int/rec/T-REC-X.200)); IETF RFC 1122 (*Requirements for Internet Hosts — Communication Layers*, `rfc-editor.org`); IETF RFC 3439 (*Some Internet Architectural Guidelines and Philosophy*, `rfc-editor.org`).
4. **Constrained Nodes, LPWAN & 6LoWPAN:** IETF RFC 7228 (*Terminology for Constrained-Node Networks*); IETF RFC 8200 (*IPv6 Specification*); IETF RFC 4944 & RFC 6282 (*IPv6/IPHC over IEEE 802.15.4*); IETF RFC 6550 (*RPL*); IETF RFC 8376 (*LPWAN Overview*); IETF RFC 8724 & RFC 9011 (*SCHC / LoRaWAN*).
5. **Non-IP & Smart-Home Media:** ISO 11898-1 (CAN / CAN FD); Bluetooth Core Specification (ATT/GATT over L2CAP, `bluetooth.com`); Connectivity Standards Alliance Matter Specification (`csa-iot.org`).
6. **Transport, Session, Security & Codecs:** IETF RFC 9000 (*QUIC*); IETF RFC 8446 (*TLS 1.3*); IETF RFC 9146 (*DTLS 1.2 Connection ID*); IETF RFC 7252 (*CoAP*); IETF RFC 8949 (*CBOR*); IETF RFC 8613 (*OSCORE*); OASIS MQTT Version 5.0 (`docs.oasis-open.org`).
7. **Parallel Compute, JDK & Babashka:** IBTA InfiniBand Architecture Specification Vol. 1 Annex A17 (*RoCEv2*, `infinibandta.org`); IEEE 802.1Qbb (*Priority Flow Control*); Apache Arrow & Arrow Flight (`arrow.apache.org`); OpenJDK [JEP 444](https://openjdk.org/jeps/444) (*Virtual Threads*, JDK 21), JEP 454 (*Foreign Function & Memory API*, JDK 22, `openjdk.org`), JEP 517 (*HTTP/3 for the HTTP Client API*, JDK 26, `openjdk.org`); [babashka/pods](https://github.com/babashka/pods); [http-kit/http-kit](https://github.com/http-kit/http-kit); [ring-clojure/ring SPEC.md](https://github.com/ring-clojure/ring/blob/master/SPEC.md); [Babashka Book](https://book.babashka.org).
