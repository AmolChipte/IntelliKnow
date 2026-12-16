// Keeps the HTTP status, so a page can tell "not found" from other errors
export class ApiError extends Error {
  constructor(message: string, public status: number) {
    super(message);
  }
}

// Used by both api.ts (browser) and serverApi.ts (Next.js server)
export async function request<T>(baseUrl: string, path: string, options?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(baseUrl + "/api" + path, options);
  } catch {
    throw new ApiError("Backend is not running.", 503);
  }

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new ApiError(error.message || "Something went wrong.", response.status);
  }

  // Delete requests do not return any data
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json();
}
