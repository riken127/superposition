package io.superposition.lifecyclegraph.api.grpc

trait GrpcServer:
  def start(): Either[GrpcServerError, Unit]

  def stop(): Unit

final case class GrpcServerError(message: String)
