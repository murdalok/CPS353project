# nth Prime Computation

## Computation

The computation performed by the system will be finding the nth prime
number, where `n` is a positive integer provided as input.

The system will test successive integers to determine whether they are
prime until it has found `n` prime numbers. It will then return the nth
prime number as the output.

### Example

For an input of:

```text
6
```

The output would be:

```text
13
```

This is because the first six prime numbers are:

`2, 3, 5, 7, 11, 13`

Therefore, 13 is the 6th prime number.

## System Diagram

The system consists of a user, a computation engine, and a data storage
system. The computation engine contains a job handler and computation
handler.

![System Diagram](docs/systemdiagram.png)

## Multi-threading

`MultiThreadedJobHandler` is a multi-threaded implementation of `ComputeEngineAPI`.
It splits the input into one task per number and runs them on a fixed thread pool
(`Executors.newFixedThreadPool`).

**Thread limit: 4 threads** (`MultiThreadedJobHandler.MAX_THREADS`).

Results are collected from the futures in input order, so the output is exactly the
same as the single-threaded `JobHandler`. Both handlers share their validation,
read/write and error-handling logic through `AbstractJobHandler`.
