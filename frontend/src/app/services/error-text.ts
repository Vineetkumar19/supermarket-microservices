import { HttpErrorResponse } from '@angular/common/http';

// turns backend ErrorResponse into one line for the screen
export function errorText(err: HttpErrorResponse): string {
  if (err.status === 0) {
    return 'Server not reachable. Is api-gateway running on 8080?';
  }
  let body = err.error;
  if (!body || !body.message) {
    return 'Error ' + err.status;
  }

  let text = body.message;
  if (body.errors) {
    let fields = Object.keys(body.errors);
    for (let i = 0; i < fields.length; i++) {
      text = text + ' | ' + fields[i] + ': ' + body.errors[fields[i]];   // field errors from @Valid
    }
  }
  return text;
}
