import { Serdeable } from "java:io.micronaut.serde.annotation";

@Serdeable
export class Cart {
    constructor(readonly items: string[] = []) {
    }
}
