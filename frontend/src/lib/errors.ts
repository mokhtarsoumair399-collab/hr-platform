import { AxiosError } from "axios";

type ApiErrorBody = {
  message?: string;
  error?: string;
  detail?: string;
};

export function getErrorMessage(error: unknown, fallback = "Request failed") {
  if (error instanceof AxiosError) {
    const body = error.response?.data as ApiErrorBody | string | undefined;
    if (typeof body === "string" && body.length > 0) {
      return body;
    }
    if (typeof body === "object" && body?.message) {
      return body.message;
    }
    if (typeof body === "object" && body?.detail) {
      return body.detail;
    }
    if (typeof body === "object" && body?.error) {
      return body.error;
    }
  }

  if (error instanceof Error && error.message) {
    return error.message;
  }

  return fallback;
}
