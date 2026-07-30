import { describe, expect, it } from "vitest";
import { ApiError } from "./client";

describe("ApiError", () => {
  it("stores status and message", () => {
    const err = new ApiError(400, "bad request", "VALIDATION_FAILED");
    expect(err.status).toBe(400);
    expect(err.message).toBe("bad request");
    expect(err.code).toBe("VALIDATION_FAILED");
  });
});
