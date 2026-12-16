// "gemini" becomes "Gemini"
export function formatProvider(name: string) {
  return name.charAt(0).toUpperCase() + name.slice(1);
}

export function getErrorMessage(error: unknown) {
  return error instanceof Error ? error.message : "Something went wrong.";
}
