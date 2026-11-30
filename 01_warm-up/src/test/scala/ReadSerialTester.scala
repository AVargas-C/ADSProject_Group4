// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  "ReadSerial" should "work" in {
    test(new ReadSerial).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

       // Test 1: Idle state
      dut.io.rxd.poke(1.U)

      for (i <- 0 until 10) {
        dut.clock.step(1)
        dut.io.valid.expect(0.U)
      }

      // Test 2: All ones
      dut.io.rxd.poke(0.U)
      dut.clock.step(1)
      dut.io.valid.expect(0.U)

      for (i <- 0 until 8) {
        dut.io.rxd.poke(1.U)
        dut.clock.step(1)

        if (i < 7) {
          dut.io.valid.expect(0.U)
        }
      }

      dut.io.data.expect("b11111111".U)
      dut.io.valid.expect(1.U)

      dut.io.rxd.poke(1.U)
      dut.clock.step(1)
      dut.io.valid.expect(0.U)

      // Test 3: All zeros
      dut.io.rxd.poke(0.U)
      dut.clock.step(1)
      dut.io.valid.expect(0.U)

      for (i <- 0 until 8) {
        dut.io.rxd.poke(0.U)
        dut.clock.step(1)

        if (i < 7) {
          dut.io.valid.expect(0.U)
        }
      }

      dut.io.data.expect("b00000000".U)
      dut.io.valid.expect(1.U)

      // Test 4 and 5: All possible bytes
      // Back-to-back transmissions
      for (data <- 0 until 256) {

        // Start bit
        dut.io.rxd.poke(0.U)
        dut.clock.step(1)
        dut.io.valid.expect(0.U)

        // Data bits
        for (i <- 7 to 0 by -1) {

          val bit = (data >> i) & 1

          dut.io.rxd.poke(bit.U)
          dut.clock.step(1)

          if (i != 0) {
            dut.io.valid.expect(0.U)
          }
        }

        dut.io.data.expect(data.U)
        dut.io.valid.expect(1.U)
      }

      dut.io.rxd.poke(1.U)
      dut.clock.step(1)
      dut.io.valid.expect(0.U)

      // Test 6: Reset during transmission
      dut.io.rxd.poke(0.U)
      dut.clock.step(1)

      for (i <- 0 until 3) {
        dut.io.rxd.poke(1.U)
        dut.clock.step(1)
        dut.io.valid.expect(0.U)
      }

      // Reset
      dut.reset.poke(true.B)
      dut.clock.step(1)
      dut.reset.poke(false.B)

      // Idle after reset
      dut.io.rxd.poke(1.U)

      for (i <- 0 until 10) {
        dut.clock.step(1)
        dut.io.valid.expect(0.U)
      }

      // New transmission after reset
      dut.io.rxd.poke(0.U)
      dut.clock.step(1)
      dut.io.valid.expect(0.U)

      val data = 178

      for (i <- 7 to 0 by -1) {
        dut.io.rxd.poke(((data >> i) & 1).U)
        dut.clock.step(1)

        if (i != 0) {
          dut.io.valid.expect(0.U)
        }
      }

      dut.io.data.expect(data.U)
      dut.io.valid.expect(1.U)

      dut.io.rxd.poke(1.U)
      dut.clock.step(1)
      dut.io.valid.expect(0.U)
        }
    } 
}

