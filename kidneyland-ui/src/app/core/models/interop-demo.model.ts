/** Response from GET /hospitalizations/demo/feign/patient/{id} */
export interface FeignPatientDemoPayload {
  caller: string;
  callee: string;
  mechanism: string;
  downstreamRequest: string;
  patient: { id: number; firstName: string; lastName: string; email: string };
}
